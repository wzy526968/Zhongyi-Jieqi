package com.jieqi.yangyang.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 注册请求 */
@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度需在 3-20 位")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名仅限字母数字下划线")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在 6-32 位")
    private String password;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 30, message = "昵称过长")
    private String nickname;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 是否同时申请医生角色 */
    private Boolean applyDoctor;

    /** 医生注册扩展信息（applyDoctor=true 时必填） */
    private DoctorRegister doctor;
}
