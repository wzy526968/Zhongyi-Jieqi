package com.jieqi.yangyang.module.recommend;

import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.recommend.vo.RecommendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "三维养生推荐")
@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService service;

    @Operation(summary = "三维推荐（节气×天气×体质）；date 非空 → 按指定日期模拟")
    @GetMapping
    public Result<RecommendVO> recommend(
            @RequestParam(defaultValue = "101010100") String cityCode,
            @RequestParam(defaultValue = "PINGHE") String constitution,
            @RequestParam(required = false) String date) {
        return Result.ok(service.recommend(cityCode, constitution, date));
    }
}
