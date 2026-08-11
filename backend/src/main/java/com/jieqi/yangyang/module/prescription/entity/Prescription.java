package com.jieqi.yangyang.module.prescription.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/** 电子处方表（含独立 created_at 开具时间） */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prescriptions")
public class Prescription extends BaseEntity {

    private String orderNo;
    private Long orderId;
    private Long doctorId;
    private Long patientId;
    /** TCM/DIET/WELLNESS */
    private String type;
    private String title;
    private String diagnosis;
    private String guidance;
    private String decoctionMethod;
    private String termTaboos;
    /** JSON 已确认的用药禁忌 */
    private String conflictWarnings;
    /** ISSUED/ARCHIVED */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
