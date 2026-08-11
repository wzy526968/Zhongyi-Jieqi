package com.jieqi.yangyang.module.weather.vo;

import lombok.Data;

import java.time.LocalDate;

/** 单日预报（15 天趋势） */
@Data
public class ForecastDayVO {

    private LocalDate date;
    private Integer tempMax;
    private Integer tempMin;
    private String text;
}
