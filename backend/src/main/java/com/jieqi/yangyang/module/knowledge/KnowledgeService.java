package com.jieqi.yangyang.module.knowledge;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.PinyinUtil;
import com.jieqi.yangyang.module.knowledge.entity.RelRecipeHerb;
import com.jieqi.yangyang.module.knowledge.entity.RelRecipeSolarTerm;
import com.jieqi.yangyang.module.knowledge.entity.TcmConflictRule;
import com.jieqi.yangyang.module.knowledge.entity.TcmDietRecipe;
import com.jieqi.yangyang.module.knowledge.entity.TcmHerb;
import com.jieqi.yangyang.module.knowledge.mapper.RelRecipeHerbMapper;
import com.jieqi.yangyang.module.knowledge.mapper.RelRecipeSolarTermMapper;
import com.jieqi.yangyang.module.knowledge.mapper.TcmConflictRuleMapper;
import com.jieqi.yangyang.module.knowledge.mapper.TcmDietRecipeMapper;
import com.jieqi.yangyang.module.knowledge.mapper.TcmHerbMapper;
import com.jieqi.yangyang.module.knowledge.vo.ConflictWarningVO;
import com.jieqi.yangyang.module.knowledge.vo.RecipeDetailVO;
import com.jieqi.yangyang.module.solarterm.mapper.SolarTermMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 中药材与节气药膳知识库
 * 搜索支持：汉字名称 / 全拼 / 首字母缩写 / 别名 混合模糊匹配
 */
@Service
@RequiredArgsConstructor
public class KnowledgeService {

    private final TcmHerbMapper herbMapper;
    private final TcmDietRecipeMapper recipeMapper;
    private final RelRecipeHerbMapper recipeHerbMapper;
    private final RelRecipeSolarTermMapper recipeTermMapper;
    private final TcmConflictRuleMapper conflictRuleMapper;
    private final SolarTermMapper solarTermMapper;

    // ---------- 药材搜索 ----------

    public PageResult<TcmHerb> searchHerbs(String keyword, Integer edible, Long page, Long size) {
        LambdaQueryWrapper<TcmHerb> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim().toLowerCase().replace(" ", "");
            String kwPinyin = PinyinUtil.fullPinyin(keyword.trim());
            String kwInitials = PinyinUtil.initials(keyword.trim());
            qw.and(w -> {
                w.like(TcmHerb::getName, keyword.trim());
                // 空串会生成 LIKE '%%' 全匹配，必须跳过
                if (!kwPinyin.isEmpty()) {
                    w.or().like(TcmHerb::getPinyin, kwPinyin);
                }
                if (!kwInitials.isEmpty()) {
                    w.or().like(TcmHerb::getInitials, kwInitials);
                }
                w.or().like(TcmHerb::getAliases, keyword.trim());
                if (kw.matches("[a-z]+")) {
                    w.or().eq(TcmHerb::getPinyin, kw)
                            .or().eq(TcmHerb::getInitials, kw);
                }
            });
        }
        if (edible != null) {
            qw.eq(TcmHerb::getEdible, edible);
        }
        qw.orderByAsc(TcmHerb::getId);
        return PageResult.of(herbMapper.selectPage(new Page<>(page, size), qw));
    }

    public TcmHerb herbDetail(Long id) {
        return herbMapper.selectById(id);
    }

    /** 包含某药材的所有药膳 */
    public List<TcmDietRecipe> recipesByHerb(Long herbId) {
        List<Long> ids = recipeHerbMapper.selectList(
                        new LambdaQueryWrapper<RelRecipeHerb>().eq(RelRecipeHerb::getHerbId, herbId))
                .stream().map(RelRecipeHerb::getRecipeId).toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        return recipeMapper.selectBatchIds(ids);
    }

    // ---------- 药膳搜索 ----------

    public PageResult<TcmDietRecipe> searchRecipes(String keyword, Long termId, Long page, Long size) {
        LambdaQueryWrapper<TcmDietRecipe> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like(TcmDietRecipe::getName, keyword.trim());
        }
        if (termId != null) {
            // 按节气筛选：查该节气关联的药膳 id 集合
            List<Long> ids = recipeTermMapper.selectList(
                            new LambdaQueryWrapper<RelRecipeSolarTerm>().eq(RelRecipeSolarTerm::getTermId, termId))
                    .stream().map(RelRecipeSolarTerm::getRecipeId).toList();
            if (ids.isEmpty()) {
                return new PageResult<>(0, page, size, List.of());
            }
            qw.in(TcmDietRecipe::getId, ids);
        }
        qw.orderByAsc(TcmDietRecipe::getId);
        return PageResult.of(recipeMapper.selectPage(new Page<>(page, size), qw));
    }

    public RecipeDetailVO recipeDetail(Long id) {
        TcmDietRecipe recipe = recipeMapper.selectById(id);
        if (recipe == null) {
            return null;
        }
        RecipeDetailVO vo = new RecipeDetailVO();
        vo.setRecipe(recipe);
        List<Long> herbIds = recipeHerbMapper.selectList(
                        new LambdaQueryWrapper<RelRecipeHerb>().eq(RelRecipeHerb::getRecipeId, id))
                .stream().map(RelRecipeHerb::getHerbId).toList();
        if (!herbIds.isEmpty()) {
            vo.setHerbs(herbMapper.selectBatchIds(herbIds));
        } else {
            vo.setHerbs(List.of());
        }
        List<Long> termIds = recipeTermMapper.selectList(
                        new LambdaQueryWrapper<RelRecipeSolarTerm>().eq(RelRecipeSolarTerm::getRecipeId, id))
                .stream().map(RelRecipeSolarTerm::getTermId).toList();
        if (!termIds.isEmpty()) {
            vo.setSolarTerms(solarTermMapper.selectBatchIds(termIds));
        } else {
            vo.setSolarTerms(List.of());
        }
        return vo;
    }

    // ---------- 十八反十九畏校验 ----------

    /**
     * 校验处方药材组合是否违反禁忌。
     * @param herbIds 药材 id 列表
     * @return 冲突列表（空=无冲突）
     */
    public List<ConflictWarningVO> checkConflict(List<Long> herbIds) {
        List<ConflictWarningVO> warnings = new ArrayList<>();
        if (herbIds == null || herbIds.size() < 2) {
            return warnings;
        }
        List<TcmHerb> herbs = herbMapper.selectBatchIds(herbIds);
        List<TcmConflictRule> rules = conflictRuleMapper.selectList(null);
        for (int i = 0; i < herbs.size(); i++) {
            for (int j = i + 1; j < herbs.size(); j++) {
                TcmHerb h1 = herbs.get(i);
                TcmHerb h2 = herbs.get(j);
                List<String> g1 = groupsOf(h1);
                List<String> g2 = groupsOf(h2);
                for (TcmConflictRule rule : rules) {
                    if ((g1.contains(rule.getGroupA()) && g2.contains(rule.getGroupB()))
                            || (g1.contains(rule.getGroupB()) && g2.contains(rule.getGroupA()))) {
                        warnings.add(new ConflictWarningVO(h1.getName(), h2.getName(),
                                rule.getRuleType(), rule.getDescription()));
                    }
                }
            }
        }
        return warnings;
    }

    private List<String> groupsOf(TcmHerb h) {
        if (h.getConflictGroups() == null || h.getConflictGroups().isBlank()) {
            return List.of();
        }
        return List.of(h.getConflictGroups().split(","));
    }
}
