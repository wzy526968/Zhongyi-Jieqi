package com.jieqi.yangyang.module.usercenter.vo;

import lombok.Data;

import java.util.Map;

/** 打卡统计 */
@Data
public class CheckInStatsVO {

    /** 累计打卡总天数 */
    private long totalDays;
    /** 各五行次数 {木:x, 火:x, ...} */
    private Map<String, Long> elementCounts;
}
