package com.jieqi.yangyang.module.consultation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 问诊消息表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("consultation_message")
public class ConsultationMessage extends BaseEntity {

    private Long orderId;
    private Long senderId;
    /** TEXT/IMAGE */
    private String msgType;
    private String content;
}
