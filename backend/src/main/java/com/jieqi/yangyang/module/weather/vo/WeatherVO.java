package com.jieqi.yangyang.module.weather.vo;

import com.jieqi.yangyang.module.weather.dto.WeatherData;
import lombok.Data;

import java.time.LocalDateTime;

/** 天气响应 VO */
@Data
public class WeatherVO {

    private String cityCode;
    private String cityName;
    private String text;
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

    public static WeatherVO of(WeatherData w) {
        WeatherVO vo = new WeatherVO();
        vo.setCityCode(w.getCityCode());
        vo.setCityName(w.getCityName());
        vo.setText(w.getText());
        vo.setIcon(w.getIcon());
        vo.setTemp(w.getTemp());
        vo.setFeelsLike(w.getFeelsLike());
        vo.setHumidity(w.getHumidity());
        vo.setWindDir(w.getWindDir());
        vo.setWindScale(w.getWindScale());
        vo.setPrecip(w.getPrecip());
        vo.setPressure(w.getPressure());
        vo.setAqi(w.getAqi());
        vo.setPm25(w.getPm25());
        vo.setUv(w.getUv());
        vo.setUpdateTime(w.getUpdateTime());
        return vo;
    }
}
