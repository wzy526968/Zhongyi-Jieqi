package com.jieqi.yangyang.module.usercenter;

import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.constitution.entity.UserConstitution;
import com.jieqi.yangyang.module.prescription.entity.Prescription;
import com.jieqi.yangyang.module.usercenter.dto.CheckInRequest;
import com.jieqi.yangyang.module.usercenter.dto.RegisterDoctorRequest;
import com.jieqi.yangyang.module.usercenter.dto.UpdateProfileRequest;
import com.jieqi.yangyang.module.usercenter.entity.UserCheckIn;
import com.jieqi.yangyang.module.usercenter.vo.CheckInStatsVO;
import com.jieqi.yangyang.module.usercenter.vo.UserProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "个人中心")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserCenterController {

    private final UserCenterService service;

    @Operation(summary = "当前用户资料 + 医生资料 + 体质")
    @GetMapping("/profile")
    public Result<UserProfileVO> profile() {
        return Result.ok(service.profile());
    }

    @Operation(summary = "更新个人资料")
    @PutMapping("/profile")
    public Result<SysUser> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        return Result.ok(service.updateProfile(req));
    }

    @Operation(summary = "五行打卡")
    @PostMapping("/checkin")
    public Result<UserCheckIn> checkIn(@Valid @RequestBody CheckInRequest req) {
        return Result.ok(service.checkIn(req));
    }

    @Operation(summary = "本月打卡列表")
    @GetMapping("/checkin/month")
    public Result<List<UserCheckIn>> checkInMonth(
            @RequestParam(defaultValue = "0") int year,
            @RequestParam(defaultValue = "0") int month) {
        int y = year > 0 ? year : LocalDate.now().getYear();
        int m = month > 0 ? month : LocalDate.now().getMonthValue();
        return Result.ok(service.checkInMonth(y, m));
    }

    @Operation(summary = "打卡统计")
    @GetMapping("/checkin/stats")
    public Result<CheckInStatsVO> checkInStats() {
        return Result.ok(service.checkInStats());
    }

    @Operation(summary = "我的历史体质测试")
    @GetMapping("/constitutions")
    public Result<List<UserConstitution>> constitutions() {
        return Result.ok(service.constitutions());
    }

    @Operation(summary = "我的处方列表")
    @GetMapping("/prescriptions")
    public Result<PageResult<Prescription>> prescriptions(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.prescriptions(page, size));
    }

    @Operation(summary = "申请成为医生")
    @PostMapping("/register-doctor")
    public Result<DoctorProfile> registerDoctor(@Valid @RequestBody RegisterDoctorRequest req) {
        return Result.ok(service.registerDoctor(req));
    }

    @Operation(summary = "我的医生认证状态")
    @GetMapping("/doctor-status")
    public Result<DoctorProfile> doctorStatus() {
        return Result.ok(service.doctorStatus());
    }
}
