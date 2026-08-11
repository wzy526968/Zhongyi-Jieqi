package com.jieqi.yangyang.module.prescription.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 处方药膳引用表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rel_prescription_recipe")
public class RelPrescriptionRecipe extends BaseEntity {

    private Long prescriptionId;
    private Long recipeId;
}
