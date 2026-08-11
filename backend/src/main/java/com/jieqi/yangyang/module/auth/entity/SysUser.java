package com.jieqi.yangyang.module.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import com.jieqi.yangyang.common.enums.Role;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 用户基础表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String avatar;
    private Role role;
    /** 1=正常 0=禁用 */
    private Integer status;
}
