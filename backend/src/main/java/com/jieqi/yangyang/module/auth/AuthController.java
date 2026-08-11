package com.jieqi.yangyang.module.auth;

import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.auth.dto.LoginRequest;
import com.jieqi.yangyang.module.auth.dto.RegisterRequest;
import com.jieqi.yangyang.module.auth.vo.LoginVO;
import com.jieqi.yangyang.security.LoginUser;
import com.jieqi.yangyang.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户注册（可选申请医生）")
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterRequest req) {
        return Result.ok(authService.register(req));
    }

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    @Operation(summary = "当前登录用户")
    @GetMapping("/me")
    public Result<LoginUser> me() {
        return Result.ok(authService.loginUserByUserId(SecurityUtils.currentUserId()));
    }
}
