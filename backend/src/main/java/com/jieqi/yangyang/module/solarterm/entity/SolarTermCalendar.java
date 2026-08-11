package com.jieqi.yangyang.module.solarterm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/** 百年节气历日历表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("solar_term_calendar")
public class SolarTermCalendar extends BaseEntity {

    private Long termId;
    private Integer year;
    private LocalDate startDate;
    private LocalDate endDate;
}
