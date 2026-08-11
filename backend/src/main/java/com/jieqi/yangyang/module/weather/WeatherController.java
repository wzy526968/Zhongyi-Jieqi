package com.jieqi.yangyang.module.weather;

import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.admin.entity.SysCity;
import com.jieqi.yangyang.module.weather.vo.ForecastDayVO;
import com.jieqi.yangyang.module.weather.vo.WeatherVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "天气")
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService service;

    @Operation(summary = "实时天气（默认北京）；date 非空时按日期模拟")
    @GetMapping
    public Result<WeatherVO> weather(@RequestParam(defaultValue = "101010100") String cityCode,
                                     @RequestParam(required = false) String date) {
        return Result.ok(service.getWeather(cityCode, date));
    }

    @Operation(summary = "多日天气预报（15 天）")
    @GetMapping("/forecast")
    public Result<List<ForecastDayVO>> forecast(@RequestParam(defaultValue = "101010100") String cityCode) {
        return Result.ok(service.forecast(cityCode));
    }

    @Operation(summary = "城市列表（按名称/拼音检索）")
    @GetMapping("/cities")
    public Result<List<SysCity>> cities(@RequestParam(required = false) String keyword) {
        return Result.ok(service.listCities(keyword));
    }
}
