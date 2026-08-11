package com.jieqi.yangyang.module.knowledge.vo;

import com.jieqi.yangyang.module.knowledge.entity.TcmDietRecipe;
import com.jieqi.yangyang.module.knowledge.entity.TcmHerb;
import com.jieqi.yangyang.module.solarterm.entity.SolarTerm;
import lombok.Data;

import java.util.List;

/** 药膳详情 */
@Data
public class RecipeDetailVO {

    private TcmDietRecipe recipe;
    private List<TcmHerb> herbs;
    private List<SolarTerm> solarTerms;
}
