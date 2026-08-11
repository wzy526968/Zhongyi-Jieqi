package com.jieqi.yangyang.module.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.common.enums.ReviewStatus;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.auth.mapper.DoctorProfileMapper;
import com.jieqi.yangyang.module.auth.mapper.SysUserMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 名医列表（对外公开，供发起问诊选择医生） */
@Tag(name = "名医列表")
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorProfileMapper profileMapper;
    private final SysUserMapper userMapper;

    @GetMapping
    public Result<List<Map<String, Object>>> doctors() {
        List<DoctorProfile> profiles = profileMapper.selectList(
                new LambdaQueryWrapper<DoctorProfile>().eq(DoctorProfile::getReviewStatus, ReviewStatus.APPROVED));
        List<Map<String, Object>> list = new ArrayList<>();
        for (DoctorProfile p : profiles) {
            SysUser u = userMapper.selectById(p.getUserId());
            if (u == null || u.getStatus() != 1) {
                continue;
            }
            Map<String, Object> vo = new HashMap<>();
            vo.put("profileId", p.getId());
            vo.put("userId", u.getId());
            vo.put("nickname", u.getNickname());
            vo.put("avatar", u.getAvatar());
            vo.put("realName", p.getRealName());
            vo.put("title", p.getTitle());
            vo.put("hospital", p.getHospital());
            vo.put("dept", p.getDept());
            vo.put("specialty", p.getSpecialty());
            list.add(vo);
        }
        return Result.ok(list);
    }
}
