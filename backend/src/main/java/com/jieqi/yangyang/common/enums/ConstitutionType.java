package com.jieqi.yangyang.common.enums;

/** 九种中医体质（《中医体质分类与判定》） */
public enum ConstitutionType {
    PINGHE("平和质"),
    QIXU("气虚质"),
    YANGXU("阳虚质"),
    YINXU("阴虚质"),
    TANSHI("痰湿质"),
    SHIRE("湿热质"),
    XUEYU("血瘀质"),
    QIYU("气郁质"),
    TEBING("特禀质");

    private final String desc;

    ConstitutionType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
