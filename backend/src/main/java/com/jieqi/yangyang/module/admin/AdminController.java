package com.jieqi.yangyang.module.admin;

import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.admin.dto.UpdateTermRequest;
import com.jieqi.yangyang.module.admin.entity.SysCity;
import com.jieqi.yangyang.module.admin.entity.SysConfig;
import com.jieqi.yangyang.module.admin.vo.DoctorReviewVO;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.knowledge.entity.TcmDietRecipe;
import com.jieqi.yangyang.module.knowledge.entity.TcmHerb;
import com.jieqi.yangyang.module.recommend.entity.TcmRecommendRule;
import com.jieqi.yangyang.module.solarterm.entity.SolarTerm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "后台管理")
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService service;

    // ---------- 医生审核 ----------

    @Operation(summary = "待审核医生列表")
    @GetMapping("/doctors/pending")
    public Result<List<DoctorReviewVO>> pendingDoctors() {
        return Result.ok(service.pendingDoctors());
    }

    @Operation(summary = "审核医生")
    @PostMapping("/doctors/{profileId}/review")
    public Result<DoctorProfile> review(@PathVariable Long profileId,
                                        @RequestParam boolean approve,
                                        @RequestParam(required = false) String remark) {
        return Result.ok(service.review(profileId, approve, remark));
    }

    @Operation(summary = "全部医生（可按状态筛选）")
    @GetMapping("/doctors")
    public Result<PageResult<DoctorReviewVO>> doctors(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.doctors(status, page, size));
    }

    @Operation(summary = "仪表盘概览")
    @GetMapping("/stats/overview")
    public Result<Map<String, Long>> overview() {
        return Result.ok(service.overview());
    }

    // ---------- 知识库 CRUD ----------

    @Operation(summary = "药材列表")
    @GetMapping("/herbs")
    public Result<PageResult<TcmHerb>> herbs(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.herbs(keyword, page, size));
    }

    @Operation(summary = "新增/编辑药材（自动生成拼音）")
    @PostMapping("/herbs")
    public Result<TcmHerb> saveHerb(@RequestBody TcmHerb herb) {
        return Result.ok(service.saveHerb(herb));
    }

    @Operation(summary = "编辑药材")
    @PutMapping("/herbs")
    public Result<TcmHerb> updateHerb(@RequestBody TcmHerb herb) {
        return Result.ok(service.saveHerb(herb));
    }

    @Operation(summary = "删除药材")
    @DeleteMapping("/herbs/{id}")
    public Result<Void> deleteHerb(@PathVariable Long id) {
        service.deleteHerb(id);
        return Result.ok();
    }

    @Operation(summary = "药膳列表")
    @GetMapping("/recipes")
    public Result<PageResult<TcmDietRecipe>> recipes(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.recipes(keyword, page, size));
    }

    @Operation(summary = "新增/编辑药膳")
    @PostMapping("/recipes")
    public Result<TcmDietRecipe> saveRecipe(@RequestBody TcmDietRecipe recipe) {
        return Result.ok(service.saveRecipe(recipe));
    }

    @Operation(summary = "编辑药膳")
    @PutMapping("/recipes")
    public Result<TcmDietRecipe> updateRecipe(@RequestBody TcmDietRecipe recipe) {
        return Result.ok(service.saveRecipe(recipe));
    }

    @Operation(summary = "删除药膳")
    @DeleteMapping("/recipes/{id}")
    public Result<Void> deleteRecipe(@PathVariable Long id) {
        service.deleteRecipe(id);
        return Result.ok();
    }

    // ---------- 规则配置器 ----------

    @Operation(summary = "推荐规则列表")
    @GetMapping("/rules")
    public Result<PageResult<TcmRecommendRule>> rules(
            @RequestParam(required = false) String adviceType,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.rules(adviceType, page, size));
    }

    @Operation(summary = "新增/编辑规则")
    @PostMapping("/rules")
    public Result<TcmRecommendRule> saveRule(@RequestBody TcmRecommendRule rule) {
        return Result.ok(service.saveRule(rule));
    }

    @Operation(summary = "编辑规则")
    @PutMapping("/rules")
    public Result<TcmRecommendRule> updateRule(@RequestBody TcmRecommendRule rule) {
        return Result.ok(service.saveRule(rule));
    }

    @Operation(summary = "删除规则")
    @DeleteMapping("/rules/{id}")
    public Result<Void> deleteRule(@PathVariable Long id) {
        service.deleteRule(id);
        return Result.ok();
    }

    @Operation(summary = "启停规则")
    @PostMapping("/rules/{id}/toggle")
    public Result<TcmRecommendRule> toggleRule(@PathVariable Long id) {
        return Result.ok(service.toggleRule(id));
    }

    // ---------- 节气维护 ----------

    @Operation(summary = "节气列表")
    @GetMapping("/terms")
    public Result<List<SolarTerm>> terms() {
        return Result.ok(service.terms());
    }

    @Operation(summary = "更新节气文化字段")
    @PutMapping("/terms/{id}")
    public Result<SolarTerm> updateTerm(@PathVariable Long id, @RequestBody UpdateTermRequest req) {
        return Result.ok(service.updateTerm(id, req));
    }

    // ---------- 系统配置 ----------

    @Operation(summary = "系统配置列表")
    @GetMapping("/configs")
    public Result<List<SysConfig>> configs() {
        return Result.ok(service.configs());
    }

    @Operation(summary = "更新配置（批量）")
    @PutMapping("/configs")
    public Result<Void> updateConfigs(@RequestBody Map<String, String> configs) {
        service.updateConfigs(configs);
        return Result.ok();
    }

    // ---------- 城市 ----------

    @Operation(summary = "城市列表（分页搜索）")
    @GetMapping("/cities")
    public Result<PageResult<SysCity>> cities(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.cities(keyword, page, size));
    }
}
