package com.jieqi.yangyang.module.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.enums.ReviewStatus;
import com.jieqi.yangyang.common.enums.Role;
import com.jieqi.yangyang.module.auth.dto.DoctorRegister;
import com.jieqi.yangyang.module.auth.dto.LoginRequest;
import com.jieqi.yangyang.module.auth.dto.RegisterRequest;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.auth.mapper.DoctorProfileMapper;
import com.jieqi.yangyang.module.auth.mapper.SysUserMapper;
import com.jieqi.yangyang.module.auth.vo.LoginVO;
import com.jieqi.yangyang.security.JwtUtil;
import com.jieqi.yangyang.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 认证服务：注册 / 登录 / 当前用户 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final DoctorProfileMapper doctorProfileMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    @Transactional
    public LoginVO register(RegisterRequest req) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BizException(400, "用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getNickname());
        user.setPhone(req.getPhone());
        // 申请医生角色初始状态 = DOCTOR（需审核后启用问诊权限），未申请 = USER
        user.setRole(Boolean.TRUE.equals(req.getApplyDoctor()) ? Role.DOCTOR : Role.USER);
        user.setStatus(1);
        userMapper.insert(user);

        if (Boolean.TRUE.equals(req.getApplyDoctor())) {
            DoctorRegister d = req.getDoctor();
            if (d == null) {
                throw new BizException(400, "申请医生需填写医生资料");
            }
            DoctorProfile profile = new DoctorProfile();
            profile.setUserId(user.getId());
            profile.setRealName(d.getRealName());
            profile.setTitle(d.getTitle());
            profile.setHospital(d.getHospital());
            profile.setDept(d.getDept());
            profile.setSpecialty(d.getSpecialty());
            profile.setCertificateUrl(d.getCertificateUrl());
            profile.setReviewStatus(ReviewStatus.PENDING);
            doctorProfileMapper.insert(profile);
        }

        return buildLoginVO(user);
    }

    public LoginVO login(LoginRequest req) {
        LoginUser loginUser = (LoginUser) userDetailsService.loadUserByUsername(req.getUsername());
        if (!passwordEncoder.matches(req.getPassword(), loginUser.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (loginUser.getStatus() == null || loginUser.getStatus() != 1) {
            throw new BizException(403, "账号已被禁用");
        }
        String token = jwtUtil.generateToken(loginUser);
        return new LoginVO(token, loginUser);
    }

    /** 根据 userId 重新构建 LoginUser（刷新用户信息用） */
    public LoginUser loginUserByUserId(Long userId) {
        SysUser u = userMapper.selectById(userId);
        if (u == null) {
            throw new BizException(401, "用户不存在");
        }
        return new LoginUser(u.getId(), u.getUsername(), null, u.getNickname(),
                u.getAvatar(), u.getRole().getCode(), u.getStatus());
    }

    private LoginVO buildLoginVO(SysUser user) {
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), null,
                user.getNickname(), user.getAvatar(), user.getRole().getCode(), user.getStatus());
        String token = jwtUtil.generateToken(loginUser);
        return new LoginVO(token, loginUser);
    }
}
