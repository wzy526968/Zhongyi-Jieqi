package com.jieqi.yangyang.common.enums;

/** 电子处方类型 */
public enum PrescriptionType {
    TCM("中药处方"),
    DIET("药膳方"),
    WELLNESS("养生调理方");

    private final String desc;

    PrescriptionType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
