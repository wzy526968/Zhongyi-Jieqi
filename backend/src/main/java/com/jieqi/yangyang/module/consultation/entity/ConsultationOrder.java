package com.jieqi.yangyang.module.consultation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/** 在线问诊订单表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("consultation_order")
public class ConsultationOrder extends BaseEntity {

    private String orderNo;
    private Long patientId;
    private Long doctorId;
    /** TEXT/VIDEO */
    private String type;
    /** PENDING/ACCEPTED/IN_PROGRESS/COMPLETED/CANCELLED */
    private String status;
    private String symptom;
    /** JSON 预诊快照 {term,weather,constitution} */
    private String preConsult;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
