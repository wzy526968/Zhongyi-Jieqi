package com.jieqi.yangyang.module.consultation;

import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.consultation.dto.SendMessageRequest;
import com.jieqi.yangyang.module.consultation.dto.StartConsultationRequest;
import com.jieqi.yangyang.module.consultation.entity.ConsultationMessage;
import com.jieqi.yangyang.module.consultation.entity.ConsultationOrder;
import com.jieqi.yangyang.module.consultation.vo.OrderListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "在线问诊")
@RestController
@RequestMapping("/api/consultation")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService service;

    @Operation(summary = "患者发起问诊")
    @PostMapping("/start")
    public Result<ConsultationOrder> start(@Valid @RequestBody StartConsultationRequest req) {
        return Result.ok(service.start(req));
    }

    @Operation(summary = "我参与的问诊列表")
    @GetMapping("/my")
    public Result<PageResult<OrderListVO>> my(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.myOrders(status, page, size));
    }

    @Operation(summary = "医生工作台列表")
    @GetMapping("/doctor/orders")
    public Result<PageResult<OrderListVO>> doctorOrders(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.doctorOrders(page, size));
    }

    @Operation(summary = "医生接诊")
    @PostMapping("/{orderId}/accept")
    public Result<ConsultationOrder> accept(@PathVariable Long orderId) {
        return Result.ok(service.accept(orderId));
    }

    @Operation(summary = "医生开始问诊")
    @PostMapping("/{orderId}/start")
    public Result<ConsultationOrder> startSession(@PathVariable Long orderId) {
        return Result.ok(service.startSession(orderId));
    }

    @Operation(summary = "完成问诊")
    @PostMapping("/{orderId}/complete")
    public Result<ConsultationOrder> complete(@PathVariable Long orderId) {
        return Result.ok(service.complete(orderId));
    }

    @Operation(summary = "患者取消问诊")
    @PostMapping("/{orderId}/cancel")
    public Result<ConsultationOrder> cancel(@PathVariable Long orderId) {
        return Result.ok(service.cancel(orderId));
    }

    @Operation(summary = "消息列表")
    @GetMapping("/{orderId}/messages")
    public Result<PageResult<ConsultationMessage>> messages(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "20") Long size) {
        return Result.ok(service.messages(orderId, page, size));
    }

    @Operation(summary = "发送消息")
    @PostMapping("/{orderId}/messages")
    public Result<ConsultationMessage> sendMessage(@PathVariable Long orderId,
                                                   @Valid @RequestBody SendMessageRequest req) {
        return Result.ok(service.sendMessage(orderId, req));
    }

    @Operation(summary = "预诊快照")
    @GetMapping("/{orderId}/pre-consult")
    public Result<Map<String, Object>> preConsult(@PathVariable Long orderId) {
        return Result.ok(service.preConsult(orderId));
    }
}
