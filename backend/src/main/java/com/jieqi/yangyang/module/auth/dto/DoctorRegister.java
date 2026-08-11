package com.jieqi.yangyang.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 医生注册扩展信息 */
@Data
public class DoctorRegister {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "职称不能为空")
    private String title;

    @NotBlank(message = "所在医院不能为空")
    private String hospital;

    private String dept;

    @NotBlank(message = "擅长领域不能为空")
    private String specialty;

    private String certificateUrl;
}
