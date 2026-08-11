package com.jieqi.yangyang.module.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.enums.AdviceType;
import com.jieqi.yangyang.common.enums.ConstitutionType;
import com.jieqi.yangyang.module.recommend.entity.TcmRecommendRule;
import com.jieqi.yangyang.module.recommend.mapper.TcmRecommendRuleMapper;
import com.jieqi.yangyang.module.recommend.vo.RecommendVO;
import com.jieqi.yangyang.module.recommend.vo.RuleVO;
import com.jieqi.yangyang.module.recommend.vo.WeatherWarningVO;
import com.jieqi.yangyang.module.solarterm.SolarTermService;
import com.jieqi.yangyang.module.solarterm.vo.SolarTermDetailVO;
import com.jieqi.yangyang.module.weather.WeatherService;
import com.jieqi.yangyang.module.weather.vo.WeatherVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 三维养生推荐引擎：节气 × 天气 × 体质
 * 规则匹配：优先精确(节气+体质)，回落仅节气 → 仅体质 → 通用，天气条件逐项过滤
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendService {

    private final TcmRecommendRuleMapper ruleMapper;
    private final SolarTermService solarTermService;
    private final WeatherService weatherService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public RecommendVO recommend(String cityCode, String constitution, String date) {
        SolarTermDetailVO term = solarTermService.current(date);
        WeatherVO weather = weatherService.getWeather(cityCode, date);
        String cons = constitution == null || constitution.isBlank() ? "PINGHE" : constitution;
        try {
            ConstitutionType.valueOf(cons);
        } catch (Exception e) {
            throw new BizException(400, "未知体质类型");
        }

        // 结果缓存：节气+城市+体质 维度（天气已含）
        String cacheKey = "recommend:" + term.getTerm().getId() + ":" + cityCode + ":" + cons;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof RecommendVO vo) {
            return vo;
        }

        // 加载全部启用规则，内存匹配（规则量小，一次查询简单可靠）
        List<TcmRecommendRule> allRules = ruleMapper.selectList(
                new LambdaQueryWrapper<TcmRecommendRule>().eq(TcmRecommendRule::getEnabled, 1));

        RecommendVO vo = new RecommendVO();
        vo.setTerm(term);
        vo.setWeather(weather);
        vo.setConstitution(cons);
        vo.setConstitutionName(ConstitutionType.valueOf(cons).getDesc());
        vo.setWarnings(buildWarnings(weather));

        Map<String, List<RuleVO>> groups = new LinkedHashMap<>();
        for (AdviceType type : AdviceType.values()) {
            List<RuleVO> rules = matchGroups(allRules, term.getTerm().getId(), cons, type.name(), weather);
            groups.put(type.name(), rules);
        }
        vo.setGroups(groups);

        redisTemplate.opsForValue().set(cacheKey, vo, 30, TimeUnit.MINUTES);
        return vo;
    }

    /** 分级回落匹配：节气×体质 → 节气 → 体质 → 通用天气 → 无天气条件兜底 */
    private List<RuleVO> matchGroups(List<TcmRecommendRule> allRules, Long termId, String cons,
                                     String adviceType, WeatherVO weather) {
        List<RuleVO> result = match(allRules, termId, cons, adviceType, weather);
        if (result.isEmpty()) {
            result = match(allRules, termId, null, adviceType, weather);
        }
        if (result.isEmpty()) {
            result = match(allRules, null, cons, adviceType, weather);
        }
        if (result.isEmpty()) {
            result = match(allRules, null, null, adviceType, weather);
        }
        if (result.isEmpty()) {
            // ponytail: 极端天气不在任何档时，无天气条件兜底取 1 条，避免空区域且不把互斥天气档全放出
            result = match(allRules, null, null, adviceType, null);
            return result.stream().limit(1).toList();
        }
        return result.stream().limit(3).toList();
    }

    private List<RuleVO> match(List<TcmRecommendRule> rules, Long termId, String cons,
                               String adviceType, WeatherVO weather) {
        return rules.stream()
                .filter(r -> r.getAdviceType().equals(adviceType))
                .filter(r -> r.getTermId() == null || r.getTermId().equals(termId))
                .filter(r -> r.getConstitution() == null || r.getConstitution().equals(cons))
                .filter(r -> weatherMatch(r.getWeatherCondition(), weather))
                .sorted(Comparator.comparing(TcmRecommendRule::getPriority, Comparator.reverseOrder()))
                .map(this::toRuleVO)
                .toList();
    }

    /** 天气条件匹配：JSON 中非 null 项需被实际天气满足 */
    private boolean weatherMatch(String conditionJson, WeatherVO w) {
        // 规则无天气条件（或兜底时天气缺失）：仅无条件规则可放行，避免夏天命中"严寒穿衣"这类有条件的互斥档
        if (conditionJson == null || conditionJson.isBlank() || w == null) {
            return conditionJson == null || conditionJson.isBlank();
        }
        try {
            Map<String, Object> cond = objectMapper.readValue(conditionJson,
                    new TypeReference<Map<String, Object>>() {});
            if (cond.get("temp_min") != null && w.getTemp() != null
                    && w.getTemp() < ((Number) cond.get("temp_min")).doubleValue()) {
                return false;
            }
            if (cond.get("temp_max") != null && w.getTemp() != null
                    && w.getTemp() > ((Number) cond.get("temp_max")).doubleValue()) {
                return false;
            }
            if (cond.get("humidity") != null && w.getHumidity() != null
                    && w.getHumidity() < ((Number) cond.get("humidity")).doubleValue()) {
                return false;
            }
            if (cond.get("wind_level") != null && w.getWindScale() != null
                    && w.getWindScale() < ((Number) cond.get("wind_level")).intValue()) {
                return false;
            }
            if (cond.get("aqi") != null && w.getAqi() != null
                    && w.getAqi() < ((Number) cond.get("aqi")).intValue()) {
                return false;
            }
            if (cond.get("uv") != null && w.getUv() != null
                    && w.getUv() < ((Number) cond.get("uv")).intValue()) {
                return false;
            }
            return true;
        } catch (Exception e) {
            log.warn("天气条件 JSON 解析失败: {}", conditionJson);
            return true;
        }
    }

    private RuleVO toRuleVO(TcmRecommendRule r) {
        RuleVO vo = new RuleVO();
        vo.setRuleId(r.getId());
        vo.setAdviceType(r.getAdviceType());
        try {
            Map<String, Object> content = objectMapper.readValue(r.getContent(),
                    new TypeReference<Map<String, Object>>() {});
            vo.setTitle((String) content.getOrDefault("title", "养生建议"));
            vo.setItems((List<String>) content.getOrDefault("items", List.of()));
            vo.setTip((String) content.get("tip"));
        } catch (Exception e) {
            log.warn("规则内容解析失败 id={}", r.getId());
        }
        return vo;
    }

    /** 气象预警 → 中医防病建议 */
    private List<WeatherWarningVO> buildWarnings(WeatherVO w) {
        List<WeatherWarningVO> warnings = new ArrayList<>();
        if (w.getTemp() != null && w.getTemp() < 0) {
            warnings.add(new WeatherWarningVO("COLD", "寒潮低温预警",
                    "气温骤降易诱发感冒、哮喘与心脑血管疾病。注意头颈足踝保暖，晨起勿急于外出，可饮生姜红糖水温阳。",
                    true));
        }
        if (w.getWindScale() != null && w.getWindScale() >= 7) {
            warnings.add(new WeatherWarningVO("WIND", "大风预警",
                    "风邪最易伤人，注意护住风池风府穴，减少户外停留，谨防偏头痛与关节受风。",
                    true));
        }
        if (w.getAqi() != null && w.getAqi() >= 150) {
            warnings.add(new WeatherWarningVO("HAZE", "雾霾污染预警",
                    "霾天易诱发呼吸道疾病，外出佩戴 N95 口罩，减少户外运动，可食雪梨银耳羹润肺。",
                    true));
        }
        if (w.getUv() != null && w.getUv() >= 8) {
            warnings.add(new WeatherWarningVO("UV", "紫外线强预警",
                    "日间紫外线强烈，外出做好防晒，避免 10-16 时长时间暴晒，防中暑。",
                    false));
        }
        return warnings;
    }
}
