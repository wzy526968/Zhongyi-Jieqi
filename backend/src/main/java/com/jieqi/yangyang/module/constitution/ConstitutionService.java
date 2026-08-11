package com.jieqi.yangyang.module.constitution;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.enums.ConstitutionType;
import com.jieqi.yangyang.module.constitution.dto.SubmitTestRequest;
import com.jieqi.yangyang.module.constitution.entity.ConstitutionQuestion;
import com.jieqi.yangyang.module.constitution.entity.UserConstitution;
import com.jieqi.yangyang.module.constitution.mapper.ConstitutionQuestionMapper;
import com.jieqi.yangyang.module.constitution.mapper.UserConstitutionMapper;
import com.jieqi.yangyang.module.constitution.vo.ConstitutionResultVO;
import com.jieqi.yangyang.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 九种体质自测与评分 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConstitutionService {

    private final ConstitutionQuestionMapper questionMapper;
    private final UserConstitutionMapper userConstitutionMapper;
    private final ObjectMapper objectMapper;

    public List<ConstitutionQuestion> questions() {
        return questionMapper.selectList(new LambdaQueryWrapper<ConstitutionQuestion>()
                .orderByAsc(ConstitutionQuestion::getQType, ConstitutionQuestion::getId));
    }

    /** 提交答案 → 计分 → 判定体质 → 保存 */
    @Transactional
    public ConstitutionResultVO submit(SubmitTestRequest req) {
        Map<Long, Integer> chosen = new HashMap<>();
        for (SubmitTestRequest.Answer a : req.getAnswers()) {
            chosen.put(a.getQuestionId(), a.getOption() == null ? 0 : a.getOption());
        }
        List<ConstitutionQuestion> all = questionMapper.selectList(null);
        if (all.isEmpty()) {
            throw new BizException(500, "自测题库为空");
        }

        // 按体质维度汇总原始分
        Map<String, Integer> raw = new LinkedHashMap<>();
        for (ConstitutionQuestion q : all) {
            Integer opt = chosen.getOrDefault(q.getId(), 0);
            int score = opt == 0 ? q.getScoreA() : q.getScoreB();
            raw.merge(q.getQType(), score, Integer::sum);
        }

        // 转化分 = (原始分 - 题数) / (题数*4) * 100（每题满5，最低1）
        Map<String, Integer> converted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : raw.entrySet()) {
            int count = (int) all.stream().filter(q -> q.getQType().equals(e.getKey())).count();
            int score = (int) Math.round((e.getValue() - count) * 100.0 / (count * 4.0));
            converted.put(e.getKey(), score);
        }

        String type = determineType(converted);
        ConstitutionResultVO vo = new ConstitutionResultVO();
        vo.setConstitutionType(type);
        vo.setConstitutionName(ConstitutionType.valueOf(type).getDesc());
        vo.setScores(converted);
        vo.setSummary(buildSummary(type, converted));

        // 登录用户保存最新体质报告
        Long userId = SecurityUtils.currentUserId();
        if (userId != null) {
            UserConstitution uc = new UserConstitution();
            uc.setUserId(userId);
            uc.setTestDate(LocalDate.now());
            uc.setConstitutionType(type);
            uc.setScores(writeScores(converted));
            uc.setSummary(vo.getSummary());
            userConstitutionMapper.insert(uc);
        }
        return vo;
    }

    /** 判定：平和质≥60 → 平和；否则取偏颇体质最高分；<40 视为平和 */
    private String determineType(Map<String, Integer> scores) {
        int pinghe = scores.getOrDefault("PINGHE", 0);
        List<Map.Entry<String, Integer>> biased = scores.entrySet().stream()
                .filter(e -> !e.getKey().equals("PINGHE"))
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .toList();
        int top = biased.isEmpty() ? 0 : biased.get(0).getValue();
        if (pinghe >= 60 && top < 60) {
            return "PINGHE";
        }
        if (biased.isEmpty() || top < 40) {
            return "PINGHE";
        }
        return biased.get(0).getKey();
    }

    private String buildSummary(String type, Map<String, Integer> scores) {
        String name = ConstitutionType.valueOf(type).getDesc();
        int maxScore = scores.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        return name + "（转化分 " + maxScore + " 分）。" + switch (type) {
            case "PINGHE" -> "阴阳气血调和，体态适中，建议保持规律作息与适度运动，顺时养生。";
            case "QIXU" -> "元气不足，易疲乏气短，建议补气健脾，适量温和运动，注意防感冒。";
            case "YANGXU" -> "阳气偏虚，畏寒怕冷，建议温阳散寒，忌生冷，可艾灸关元命门。";
            case "YINXU" -> "阴液亏少，易口干烦热，建议滋阴润燥，忌辛辣熬夜，早睡养阴。";
            case "TANSHI" -> "痰湿内蕴，体态偏胖，建议健脾祛湿，少食肥甘厚味，坚持运动。";
            case "SHIRE" -> "湿热内蕴，易生痤疮口苦，建议清热利湿，忌辛辣油腻饮酒。";
            case "XUEYU" -> "血行不畅，易有瘀斑疼痛，建议活血化瘀，适度运动促循环。";
            case "QIYU" -> "气机郁滞，情绪易低沉，建议疏肝理气，多运动多社交。";
            case "TEBING" -> "先天易过敏，建议避让过敏原，固护卫气，饮食清淡。";
            default -> "";
        };
    }

    private String writeScores(Map<String, Integer> scores) {
        try {
            return objectMapper.writeValueAsString(scores);
        } catch (Exception e) {
            return "{}";
        }
    }

    /** 用户最近一次体质报告 */
    public ConstitutionResultVO myLatest() {
        Long userId = SecurityUtils.currentUserId();
        if (userId == null) {
            return null;
        }
        UserConstitution latest = userConstitutionMapper.selectOne(
                new LambdaQueryWrapper<UserConstitution>()
                        .eq(UserConstitution::getUserId, userId)
                        .orderByDesc(UserConstitution::getTestDate)
                        .last("LIMIT 1"));
        if (latest == null) {
            return null;
        }
        ConstitutionResultVO vo = new ConstitutionResultVO();
        vo.setConstitutionType(latest.getConstitutionType());
        vo.setConstitutionName(ConstitutionType.valueOf(latest.getConstitutionType()).getDesc());
        vo.setSummary(latest.getSummary());
        try {
            vo.setScores(objectMapper.readValue(latest.getScores(), new TypeReference<>() {}));
        } catch (Exception ignored) {
        }
        return vo;
    }
}
