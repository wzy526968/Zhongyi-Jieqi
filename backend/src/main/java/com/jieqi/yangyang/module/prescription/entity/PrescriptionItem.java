package com.jieqi.yangyang.module.prescription.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 处方条目表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prescription_item")
public class PrescriptionItem extends BaseEntity {

    private Long prescriptionId;
    private Long herbId;
    private String herbName;
    private String dosage;
    private String unit;
    private String note;
}
