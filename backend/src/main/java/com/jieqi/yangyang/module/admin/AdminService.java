package com.jieqi.yangyang.module.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.PinyinUtil;
import com.jieqi.yangyang.common.enums.ReviewStatus;
import com.jieqi.yangyang.common.enums.Role;
import com.jieqi.yangyang.module.admin.dto.UpdateTermRequest;
import com.jieqi.yangyang.module.admin.entity.SysCity;
import com.jieqi.yangyang.module.admin.entity.SysConfig;
import com.jieqi.yangyang.module.admin.mapper.SysCityMapper;
import com.jieqi.yangyang.module.admin.mapper.SysConfigMapper;
import com.jieqi.yangyang.module.admin.vo.DoctorReviewVO;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.auth.mapper.DoctorProfileMapper;
import com.jieqi.yangyang.module.auth.mapper.SysUserMapper;
import com.jieqi.yangyang.module.community.mapper.DoctorCommunityPostMapper;
import com.jieqi.yangyang.module.consultation.mapper.ConsultationOrderMapper;
import com.jieqi.yangyang.module.knowledge.entity.TcmDietRecipe;
import com.jieqi.yangyang.module.knowledge.entity.TcmHerb;
import com.jieqi.yangyang.module.knowledge.mapper.TcmDietRecipeMapper;
import com.jieqi.yangyang.module.knowledge.mapper.TcmHerbMapper;
import com.jieqi.yangyang.module.prescription.mapper.PrescriptionMapper;
import com.jieqi.yangyang.module.recommend.entity.TcmRecommendRule;
import com.jieqi.yangyang.module.recommend.mapper.TcmRecommendRuleMapper;
import com.jieqi.yangyang.module.solarterm.entity.SolarTerm;
import com.jieqi.yangyang.module.solarterm.mapper.SolarTermMapper;
import com.jieqi.yangyang.module.usercenter.mapper.UserCheckInMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 后台管理 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final SysUserMapper userMapper;
    private final DoctorProfileMapper doctorProfileMapper;
    private final SysCityMapper cityMapper;
    private final SysConfigMapper configMapper;
    private final TcmHerbMapper herbMapper;
    private final TcmDietRecipeMapper recipeMapper;
    private final TcmRecommendRuleMapper ruleMapper;
    private final SolarTermMapper termMapper;
    private final ConsultationOrderMapper consultationOrderMapper;
    private final PrescriptionMapper prescriptionMapper;
    private final DoctorCommunityPostMapper postMapper;
    private final UserCheckInMapper checkInMapper;
    private final ObjectMapper objectMapper;

    // ---------- 医生审核 ----------

    /** 待审核医生列表 */
    public List<DoctorReviewVO> pendingDoctors() {
        List<DoctorProfile> profiles = doctorProfileMapper.selectList(
                new LambdaQueryWrapper<DoctorProfile>()
                        .eq(DoctorProfile::getReviewStatus, ReviewStatus.PENDING)
                        .orderByAsc(DoctorProfile::getId));
        return toReviewVOs(profiles);
    }

    /** 审核通过/拒绝 */
    @Transactional
    public DoctorProfile review(Long profileId, boolean approve, String remark) {
        DoctorProfile profile = doctorProfileMapper.selectById(profileId);
        if (profile == null) {
            throw new BizException(404, "医生申请不存在");
        }
        if (!ReviewStatus.PENDING.equals(profile.getReviewStatus())) {
            throw new BizException(400, "该申请已审核，请勿重复操作");
        }
        if (approve) {
            profile.setReviewStatus(ReviewStatus.APPROVED);
            profile.setReviewRemark(remark);
            SysUser user = userMapper.selectById(profile.getUserId());
            if (user != null) {
                user.setRole(Role.DOCTOR);
                userMapper.updateById(user);
            }
        } else {
            profile.setReviewStatus(ReviewStatus.REJECTED);
            profile.setReviewRemark(remark);
            SysUser user = userMapper.selectById(profile.getUserId());
            if (user != null && Role.DOCTOR.equals(user.getRole())) {
                user.setRole(Role.USER);
                userMapper.updateById(user);
            }
        }
        doctorProfileMapper.updateById(profile);
        return profile;
    }

    /** 全部医生（可按审核状态筛选） */
    public PageResult<DoctorReviewVO> doctors(String status, Long page, Long size) {
        LambdaQueryWrapper<DoctorProfile> qw = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            qw.eq(DoctorProfile::getReviewStatus, status);
        }
        qw.orderByAsc(DoctorProfile::getId);
        Page<DoctorProfile> p = doctorProfileMapper.selectPage(new Page<>(page, size), qw);
        return new PageResult<>(p.getTotal(), p.getCurrent(), p.getSize(), toReviewVOs(p.getRecords()));
    }

    // ---------- 仪表盘 ----------

    /** 概览统计 */
    public Map<String, Long> overview() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, Role.USER)));
        stats.put("doctorCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, Role.DOCTOR)));
        stats.put("consultationCount", consultationOrderMapper.selectCount(null));
        stats.put("prescriptionCount", prescriptionMapper.selectCount(null));
        stats.put("postCount", postMapper.selectCount(null));
        stats.put("checkInCount", checkInMapper.selectCount(null));
        return stats;
    }

    // ---------- 知识库 CRUD ----------

    public PageResult<TcmHerb> herbs(String keyword, Long page, Long size) {
        LambdaQueryWrapper<TcmHerb> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(TcmHerb::getName, keyword.trim())
                    .or().like(TcmHerb::getPinyin, PinyinUtil.fullPinyin(keyword.trim()))
                    .or().like(TcmHerb::getInitials, PinyinUtil.initials(keyword.trim())));
        }
        qw.orderByAsc(TcmHerb::getId);
        return PageResult.of(herbMapper.selectPage(new Page<>(page, size), qw));
    }

    @Transactional
    public TcmHerb saveHerb(TcmHerb herb) {
        if (herb.getId() == null) {
            fillPinyin(herb);
            herbMapper.insert(herb);
        } else {
            TcmHerb exists = herbMapper.selectById(herb.getId());
            if (exists == null) {
                throw new BizException(404, "药材不存在");
            }
            // 名称变化时重建拼音检索列
            if (herb.getName() != null && !herb.getName().equals(exists.getName())) {
                fillPinyin(herb);
            }
            herbMapper.updateById(herb);
        }
        return herb;
    }

    public void deleteHerb(Long id) {
        if (herbMapper.selectById(id) == null) {
            throw new BizException(404, "药材不存在");
        }
        herbMapper.deleteById(id);
    }

    public PageResult<TcmDietRecipe> recipes(String keyword, Long page, Long size) {
        LambdaQueryWrapper<TcmDietRecipe> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like(TcmDietRecipe::getName, keyword.trim());
        }
        qw.orderByAsc(TcmDietRecipe::getId);
        return PageResult.of(recipeMapper.selectPage(new Page<>(page, size), qw));
    }

    @Transactional
    public TcmDietRecipe saveRecipe(TcmDietRecipe recipe) {
        if (recipe.getId() == null) {
            if (recipe.getRefCount() == null) {
                recipe.setRefCount(0);
            }
            recipeMapper.insert(recipe);
        } else {
            if (recipeMapper.selectById(recipe.getId()) == null) {
                throw new BizException(404, "药膳不存在");
            }
            recipeMapper.updateById(recipe);
        }
        return recipe;
    }

    public void deleteRecipe(Long id) {
        if (recipeMapper.selectById(id) == null) {
            throw new BizException(404, "药膳不存在");
        }
        recipeMapper.deleteById(id);
    }

    // ---------- 规则配置器 ----------

    public PageResult<TcmRecommendRule> rules(String adviceType, Long page, Long size) {
        LambdaQueryWrapper<TcmRecommendRule> qw = new LambdaQueryWrapper<>();
        if (adviceType != null && !adviceType.isBlank()) {
            qw.eq(TcmRecommendRule::getAdviceType, adviceType);
        }
        qw.orderByAsc(TcmRecommendRule::getId);
        return PageResult.of(ruleMapper.selectPage(new Page<>(page, size), qw));
    }

    @Transactional
    public TcmRecommendRule saveRule(TcmRecommendRule rule) {
        validateJson(rule.getWeatherCondition(), "weather_condition");
        validateJson(rule.getContent(), "content");
        if (rule.getId() == null) {
            if (rule.getEnabled() == null) {
                rule.setEnabled(1);
            }
            if (rule.getPriority() == null) {
                rule.setPriority(0);
            }
            ruleMapper.insert(rule);
        } else {
            if (ruleMapper.selectById(rule.getId()) == null) {
                throw new BizException(404, "规则不存在");
            }
            ruleMapper.updateById(rule);
        }
        return rule;
    }

    public void deleteRule(Long id) {
        if (ruleMapper.selectById(id) == null) {
            throw new BizException(404, "规则不存在");
        }
        ruleMapper.deleteById(id);
    }

    @Transactional
    public TcmRecommendRule toggleRule(Long id) {
        TcmRecommendRule rule = ruleMapper.selectById(id);
        if (rule == null) {
            throw new BizException(404, "规则不存在");
        }
        rule.setEnabled(rule.getEnabled() != null && rule.getEnabled() == 1 ? 0 : 1);
        ruleMapper.updateById(rule);
        return rule;
    }

    // ---------- 节气维护 ----------

    public List<SolarTerm> terms() {
        return termMapper.selectList(new LambdaQueryWrapper<SolarTerm>().orderByAsc(SolarTerm::getOrderNo));
    }

    @Transactional
    public SolarTerm updateTerm(Long id, UpdateTermRequest req) {
        SolarTerm term = termMapper.selectById(id);
        if (term == null) {
            throw new BizException(404, "节气不存在");
        }
        if (req.getIntro() != null) {
            term.setIntro(req.getIntro());
        }
        if (req.getOrigin() != null) {
            term.setOrigin(req.getOrigin());
        }
        if (req.getPoem() != null) {
            term.setPoem(req.getPoem());
        }
        if (req.getThemeColors() != null) {
            term.setThemeColors(req.getThemeColors());
        }
        if (req.getIconName() != null) {
            term.setIconName(req.getIconName());
        }
        termMapper.updateById(term);
        return term;
    }

    // ---------- 系统配置 ----------

    public List<SysConfig> configs() {
        return configMapper.selectList(new LambdaQueryWrapper<SysConfig>().orderByAsc(SysConfig::getId));
    }

    /** 批量/单条更新配置 {configKey: value} */
    @Transactional
    public void updateConfigs(Map<String, String> configs) {
        for (Map.Entry<String, String> e : configs.entrySet()) {
            SysConfig cfg = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                    .eq(SysConfig::getConfigKey, e.getKey()));
            if (cfg == null) {
                cfg = new SysConfig();
                cfg.setConfigKey(e.getKey());
                cfg.setConfigValue(e.getValue());
                configMapper.insert(cfg);
            } else {
                cfg.setConfigValue(e.getValue());
                configMapper.updateById(cfg);
            }
        }
    }

    // ---------- 城市 ----------

    public PageResult<SysCity> cities(String keyword, Long page, Long size) {
        LambdaQueryWrapper<SysCity> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(SysCity::getName, keyword.trim())
                    .or().like(SysCity::getPinyin, keyword.trim().toLowerCase())
                    .or().like(SysCity::getProvince, keyword.trim()));
        }
        qw.orderByAsc(SysCity::getId);
        return PageResult.of(cityMapper.selectPage(new Page<>(page, size), qw));
    }

    // ---------- 私有 ----------

    private List<DoctorReviewVO> toReviewVOs(List<DoctorProfile> profiles) {
        return profiles.stream().map(p -> {
            DoctorReviewVO vo = new DoctorReviewVO();
            vo.setProfile(p);
            vo.setUser(userMapper.selectById(p.getUserId()));
            return vo;
        }).toList();
    }

    private void fillPinyin(TcmHerb herb) {
        herb.setPinyin(PinyinUtil.fullPinyin(herb.getName()));
        herb.setInitials(PinyinUtil.initials(herb.getName()));
    }

    private void validateJson(String json, String field) {
        if (json == null || json.isBlank()) {
            return;
        }
        try {
            objectMapper.readTree(json);
        } catch (Exception e) {
            throw new BizException(400, field + " 不是合法 JSON");
        }
    }
}
