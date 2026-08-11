package com.jieqi.yangyang.module.usercenter.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 更新个人资料请求 */
@Data
public class UpdateProfileRequest {

    @Size(max = 30, message = "昵称过长")
    private String nickname;

    private String avatar;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
