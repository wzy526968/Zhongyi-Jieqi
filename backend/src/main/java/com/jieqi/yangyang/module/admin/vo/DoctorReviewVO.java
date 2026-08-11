package com.jieqi.yangyang.module.admin.vo;

import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import lombok.Data;

/** 医生审核/列表 VO（profile + 用户信息） */
@Data
public class DoctorReviewVO {

    private DoctorProfile profile;
    private SysUser user;
}
