package com.jieqi.yangyang.module.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 药膳药材关联表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rel_recipe_herb")
public class RelRecipeHerb extends BaseEntity {

    private Long recipeId;
    private Long herbId;
}
