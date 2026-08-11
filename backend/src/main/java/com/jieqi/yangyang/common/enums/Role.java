package com.jieqi.yangyang.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/** 系统角色（RBAC） */
public enum Role {
    USER("USER", "普通用户"),
    DOCTOR("DOCTOR", "认证医生"),
    ADMIN("ADMIN", "系统管理员");

    @EnumValue
    private final String code;
    private final String desc;

    Role(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static String authorityName(String roleCode) {
        return "ROLE_" + roleCode;
    }
}
