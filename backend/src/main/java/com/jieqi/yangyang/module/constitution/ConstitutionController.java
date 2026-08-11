package com.jieqi.yangyang.module.constitution;

import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.constitution.dto.SubmitTestRequest;
import com.jieqi.yangyang.module.constitution.entity.ConstitutionQuestion;
import com.jieqi.yangyang.module.constitution.vo.ConstitutionResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "体质自测")
@RestController
@RequestMapping("/api/constitution")
@RequiredArgsConstructor
public class ConstitutionController {

    private final ConstitutionService service;

    @Operation(summary = "自测题目")
    @GetMapping("/questions")
    public Result<List<ConstitutionQuestion>> questions() {
        return Result.ok(service.questions());
    }

    @Operation(summary = "提交自测并判定体质")
    @PostMapping("/test")
    public Result<ConstitutionResultVO> test(@Valid @RequestBody SubmitTestRequest req) {
        return Result.ok(service.submit(req));
    }

    @Operation(summary = "我的最近体质报告")
    @GetMapping("/my")
    public Result<ConstitutionResultVO> my() {
        return Result.ok(service.myLatest());
    }
}
