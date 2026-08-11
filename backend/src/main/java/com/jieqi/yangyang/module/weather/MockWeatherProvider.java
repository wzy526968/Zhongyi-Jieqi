package com.jieqi.yangyang.module.weather;

import com.jieqi.yangyang.module.weather.dto.WeatherData;
import com.jieqi.yangyang.module.weather.vo.ForecastDayVO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 模拟天气数据源（无和风 key 时兜底）。
 * 按"日期 + 城市"确定性生成，同一城市同一天结果稳定。
 */
@Component
public class MockWeatherProvider implements WeatherProvider {

    private static final String[] CONDITIONS = {"晴", "多云", "阴", "小雨", "中雨", "雷阵雨", "小雪", "雾", "晴", "多云"};

    @Override
    public WeatherData fetch(String cityCode, String cityName) {
        return fetchOn(LocalDate.now(), cityCode, cityName);
    }

    /** 指定日期的模拟天气（管理员切日期演示用）：按「日期 + 城市」确定性生成 */
    public WeatherData fetchOn(LocalDate date, String cityCode, String cityName) {
        Random r = new Random(cityCode.hashCode() * 31L + date.getDayOfYear() * 100 + date.getYear() * 7);

        int month = date.getMonthValue();
        // 季节温度基准
        double base = switch (month) {
            case 12, 1, 2 -> 2.0;       // 冬
            case 3, 4, 5 -> 15.0;       // 春
            case 6, 7, 8 -> 29.0;       // 夏
            default -> 18.0;            // 秋
        };
        double temp = base + (r.nextDouble() * 6 - 3);
        double humidity = 40 + r.nextInt(55);
        int windScale = 1 + r.nextInt(5);
        int aqi = 30 + r.nextInt(140);
        int uv = switch (month) {
            case 6, 7 -> 8 + r.nextInt(3);
            case 5, 8 -> 5 + r.nextInt(4);
            case 12, 1 -> 1 + r.nextInt(2);
            default -> 3 + r.nextInt(4);
        };

        // 天气现象与温度挂钩
        String condition;
        if (temp < 0) {
            condition = "小雪";
        } else if (humidity > 80 && windScale <= 3) {
            condition = r.nextInt(3) == 0 ? "中雨" : "小雨";
        } else if (temp > 30 && uv >= 8) {
            condition = "晴";
        } else {
            condition = CONDITIONS[r.nextInt(CONDITIONS.length)];
        }

        WeatherData w = new WeatherData();
        w.setCityCode(cityCode);
        w.setCityName(cityName);
        w.setText(condition);
        w.setIcon(switch (condition) {
            case "晴" -> "100";
            case "多云" -> "101";
            case "阴" -> "102";
            case "小雨" -> "300";
            case "中雨" -> "301";
            case "雷阵雨" -> "302";
            case "小雪" -> "400";
            case "雾" -> "501";
            default -> "999";
        });
        w.setTemp(Math.round(temp * 10) / 10.0);
        w.setFeelsLike(Math.round((temp + (humidity > 70 && temp > 28 ? 2 : 0)) * 10) / 10.0);
        w.setHumidity(Math.round(humidity * 10) / 10.0);
        w.setWindDir(new String[]{"东北", "东南", "西南", "西北", "东风", "西风", "南风", "北风"}[r.nextInt(8)] + "风");
        w.setWindScale(windScale);
        w.setPrecip(Math.round(r.nextDouble() * 5 * 10) / 10.0);
        w.setPressure(Math.round((995 + r.nextInt(40)) * 10) / 10.0);
        w.setAqi(aqi);
        w.setPm25((int) Math.round(aqi * 0.6));
        w.setUv(uv);
        w.setUpdateTime(LocalDateTime.now());
        return w;
    }

    @Override
    public List<ForecastDayVO> forecast(String cityCode, String cityName) {
        List<ForecastDayVO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 15; i++) {
            LocalDate day = today.plusDays(i);
            Random r = new Random(cityCode.hashCode() * 31L + day.getDayOfYear() * 100 + day.getYear() * 7);
            int month = day.getMonthValue();
            double base = switch (month) {
                case 12, 1, 2 -> 2.0;
                case 3, 4, 5 -> 15.0;
                case 6, 7, 8 -> 29.0;
                default -> 18.0;
            };
            ForecastDayVO vo = new ForecastDayVO();
            vo.setDate(day);
            vo.setTempMax((int) Math.round(base + r.nextDouble() * 5));
            vo.setTempMin((int) Math.round(base - 4 - r.nextDouble() * 4));
            vo.setText(CONDITIONS[r.nextInt(CONDITIONS.length)]);
            result.add(vo);
        }
        return result;
    }
}
