package com.jieqi.yangyang.module.weather;

import com.jieqi.yangyang.module.weather.dto.WeatherData;
import com.jieqi.yangyang.module.weather.vo.ForecastDayVO;

import java.util.List;

/** 天气数据源抽象 */
public interface WeatherProvider {

    /** 拉取实时天气（不缓存，由调用方缓存） */
    WeatherData fetch(String cityCode, String cityName);

    /** 拉取多日预报（不缓存，由调用方缓存）；失败/无数据返回空列表 */
    List<ForecastDayVO> forecast(String cityCode, String cityName);
}
