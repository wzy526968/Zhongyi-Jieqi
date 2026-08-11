package com.jieqi.yangyang.module.auth.vo;

import com.jieqi.yangyang.security.LoginUser;
import lombok.AllArgsConstructor;
import lombok.Data;

/** 登录成功响应 */
@Data
@AllArgsConstructor
public class LoginVO {

    private String token;
    private LoginUser user;
}
