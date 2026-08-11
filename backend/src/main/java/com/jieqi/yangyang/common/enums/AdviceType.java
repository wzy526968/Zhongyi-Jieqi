package com.jieqi.yangyang.common.enums;

/** 养生建议类型（三维推荐输出维度） */
public enum AdviceType {
    CLOTHING("穿衣指南"),
    DIET("食疗药膳"),
    ACUPOINT("重点穴位"),
    ROUTINE("起居注意"),
    EXERCISE("导引运动"),
    TRAVEL("出行参考");

    private final String desc;

    AdviceType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
