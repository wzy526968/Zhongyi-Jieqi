package com.jieqi.yangyang.module.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 药膳节气体质匹配表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rel_recipe_solar_term")
public class RelRecipeSolarTerm extends BaseEntity {

    private Long recipeId;
    private Long termId;
}
