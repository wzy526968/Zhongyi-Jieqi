package com.jieqi.yangyang.module.weather.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 实时天气数据 */
@Data
public class WeatherData implements Serializable {

    private String cityCode;
    private String cityName;
    /** 天气现象：晴/多云/阴/小雨/中雨/大雨/雷阵雨/小雪/中雪/大雪/雾霾/大风 */
    private String text;
    /** 天气现象代码（和风兼容） */
    private String icon;
    private Double temp;
    private Double feelsLike;
    private Double humidity;
    private String windDir;
    private Integer windScale;
    private Double precip;
    private Double pressure;
    private Integer aqi;
    private Integer pm25;
    private Integer uv;
    private LocalDateTime updateTime;
}
