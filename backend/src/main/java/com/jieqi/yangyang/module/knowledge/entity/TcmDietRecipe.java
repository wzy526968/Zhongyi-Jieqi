package com.jieqi.yangyang.module.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 节气药膳食谱表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tcm_diet_recipe")
public class TcmDietRecipe extends BaseEntity {

    private String name;
    private String mainIngredients;
    private String cookingSteps;
    private String suitableCrowd;
    private String tabooCrowd;
    private String images;
    private Integer refCount;
}
