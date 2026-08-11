package com.jieqi.yangyang.module.usercenter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 申请成为医生请求 */
@Data
public class RegisterDoctorRequest {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "职称不能为空")
    private String title;

    @NotBlank(message = "所在医院不能为空")
    private String hospital;

    private String dept;

    @NotBlank(message = "擅长领域不能为空")
    private String specialty;
}
