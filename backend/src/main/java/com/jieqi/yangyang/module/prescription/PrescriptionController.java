package com.jieqi.yangyang.module.prescription;

import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.prescription.dto.CreatePrescriptionRequest;
import com.jieqi.yangyang.module.prescription.entity.Prescription;
import com.jieqi.yangyang.module.prescription.vo.PrescriptionDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "电子处方")
@RestController
@RequestMapping("/api/prescription")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService service;

    @Operation(summary = "医生开方")
    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/create")
    public Result<Prescription> create(@Valid @RequestBody CreatePrescriptionRequest req) {
        return Result.ok(service.create(req));
    }

    @Operation(summary = "处方详情")
    @GetMapping("/{id}")
    public Result<PrescriptionDetailVO> detail(@PathVariable Long id) {
        return Result.ok(service.detail(id));
    }

    @Operation(summary = "我的处方（患者）")
    @GetMapping("/mine")
    public Result<PageResult<Prescription>> mine(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.mine(page, size));
    }

    @Operation(summary = "某订单的处方")
    @GetMapping("/by-order/{orderId}")
    public Result<PrescriptionDetailVO> byOrder(@PathVariable Long orderId) {
        return Result.ok(service.byOrder(orderId));
    }
}
