package com.jieqi.yangyang.module.solarterm;

import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.solarterm.entity.SolarTerm;
import com.jieqi.yangyang.module.solarterm.entity.SolarTermCalendar;
import com.jieqi.yangyang.module.solarterm.vo.SolarTermDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "节气文化")
@RestController
@RequestMapping("/api/solar-term")
@RequiredArgsConstructor
public class SolarTermController {

    private final SolarTermService service;

    @Operation(summary = "全部节气列表")
    @GetMapping("/list")
    public Result<List<SolarTerm>> list() {
        return Result.ok(service.listAll());
    }

    @Operation(summary = "节气详情（含三候）")
    @GetMapping("/{id}")
    public Result<SolarTermDetailVO> detail(@PathVariable Long id) {
        return Result.ok(service.detail(id));
    }

    @Operation(summary = "当前节气；date 非空 → 按指定日期查")
    @GetMapping("/current")
    public Result<SolarTermDetailVO> current(@RequestParam(required = false) String date) {
        return Result.ok(service.current(date));
    }

    @Operation(summary = "指定年份节气历")
    @GetMapping("/calendar")
    public Result<List<SolarTermCalendar>> calendar(@RequestParam(defaultValue = "2026") int year) {
        return Result.ok(service.yearCalendar(year));
    }
}
