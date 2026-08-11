package com.jieqi.yangyang.module.weather;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.module.admin.entity.SysCity;
import com.jieqi.yangyang.module.admin.entity.SysConfig;
import com.jieqi.yangyang.module.admin.mapper.SysCityMapper;
import com.jieqi.yangyang.module.admin.mapper.SysConfigMapper;
import com.jieqi.yangyang.module.weather.dto.WeatherData;
import com.jieqi.yangyang.module.weather.vo.ForecastDayVO;
import com.jieqi.yangyang.module.weather.vo.WeatherVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class WeatherService {

    private final MockWeatherProvider mock;
    private final QWeatherProvider qweather;
    private final SysCityMapper cityMapper;
    private final SysConfigMapper configMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /** 有和风 key → 真实天气；无 key → 模拟兜底 */
    private WeatherProvider provider() {
        SysConfig cfg = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, "weather.qweather.key"));
        return cfg != null && cfg.getConfigValue() != null && !cfg.getConfigValue().isBlank()
                ? qweather : mock;
    }

    /** 实时天气（缓存 30 分钟）；date 非空且非今天 → 按日期模拟（切日期演示用） */
    public WeatherVO getWeather(String cityCode, String date) {
        LocalDate d = parseDate(date);
        if (d == null || d.equals(LocalDate.now())) {
            return getWeather(cityCode);
        }
        SysCity city = cityMapper.selectOne(new LambdaQueryWrapper<SysCity>()
                .eq(SysCity::getCityCode, cityCode));
        if (city == null) {
            throw new BizException(404, "未找到该城市");
        }
        return WeatherVO.of(mock.fetchOn(d, cityCode, city.getName()));
    }

    /** 实时天气（缓存 30 分钟） */
    public WeatherVO getWeather(String cityCode) {
        SysCity city = cityMapper.selectOne(new LambdaQueryWrapper<SysCity>()
                .eq(SysCity::getCityCode, cityCode));
        if (city == null) {
            throw new BizException(404, "未找到该城市");
        }
        String cacheKey = "weather:" + cityCode;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof WeatherData w) {
            return WeatherVO.of(w);
        }
        WeatherData data = provider().fetch(cityCode, city.getName());
        redisTemplate.opsForValue().set(cacheKey, data, 30, TimeUnit.MINUTES);
        return WeatherVO.of(data);
    }

    /** 多日预报（缓存 1 小时） */
    public List<ForecastDayVO> forecast(String cityCode) {
        SysCity city = cityMapper.selectOne(new LambdaQueryWrapper<SysCity>()
                .eq(SysCity::getCityCode, cityCode));
        if (city == null) {
            throw new BizException(404, "未找到该城市");
        }
        String cacheKey = "weather:forecast:" + cityCode;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof ForecastDayVO) {
            return (List<ForecastDayVO>) list;
        }
        List<ForecastDayVO> data = provider().forecast(cityCode, city.getName());
        if (!data.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, data, 1, TimeUnit.HOURS);
        }
        return data;
    }

    public List<SysCity> listCities(String keyword) {
        LambdaQueryWrapper<SysCity> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(SysCity::getName, keyword).or().like(SysCity::getPinyin, keyword.toLowerCase()));
        }
        return cityMapper.selectList(qw.orderByAsc(SysCity::getId));
    }

    /** 解析 yyyy-MM-dd；null/空/非法 → null（回退今天） */
    private LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
