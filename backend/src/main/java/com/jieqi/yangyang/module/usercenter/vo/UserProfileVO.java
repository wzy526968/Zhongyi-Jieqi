package com.jieqi.yangyang.module.usercenter.vo;

import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import lombok.Data;

/** 个人中心资料 */
@Data
public class UserProfileVO {

    private SysUser user;
    private DoctorProfile doctorProfile;
    /** 最近体质类型 */
    private String constitutionType;
    private String constitutionName;
}
