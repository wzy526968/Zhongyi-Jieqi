package com.jieqi.yangyang.module.recommend.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/** 气象预警（含中医防病建议与问诊入口） */
@Data
@AllArgsConstructor
public class WeatherWarningVO {

    private String type;
    private String title;
    private String advice;
    /** 是否展示"一键问诊"入口 */
    private Boolean consultEntry;
}
