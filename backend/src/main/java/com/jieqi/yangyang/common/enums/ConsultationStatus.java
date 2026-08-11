package com.jieqi.yangyang.common.enums;

/** 问诊订单状态 */
public enum ConsultationStatus {
    PENDING("待接诊"),
    ACCEPTED("已接诊"),
    IN_PROGRESS("问诊中"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String desc;

    ConsultationStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
