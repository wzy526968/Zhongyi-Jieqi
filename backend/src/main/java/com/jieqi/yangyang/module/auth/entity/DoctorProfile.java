package com.jieqi.yangyang.module.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import com.jieqi.yangyang.common.enums.ReviewStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 医生信息扩展表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("doctor_profile")
public class DoctorProfile extends BaseEntity {

    private Long userId;
    private String realName;
    private String title;
    private String hospital;
    private String dept;
    private String specialty;
    private String certificateUrl;
    private ReviewStatus reviewStatus;
    private String reviewRemark;
}
