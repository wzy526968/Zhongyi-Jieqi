package com.jieqi.yangyang.module.consultation.vo;

import com.jieqi.yangyang.module.consultation.entity.ConsultationOrder;
import lombok.Data;

/** 问诊订单列表 VO（含对方昵称/头像、最新消息摘要） */
@Data
public class OrderListVO {

    private ConsultationOrder order;
    /** 对方（非当前用户）昵称 */
    private String peerName;
    private String peerAvatar;
    /** 对方角色: PATIENT/DOCTOR */
    private String peerRole;
    /** 最新消息摘要 */
    private String lastMsg;
}
