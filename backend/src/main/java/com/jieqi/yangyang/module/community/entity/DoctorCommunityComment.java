package com.jieqi.yangyang.module.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 医生社区评论表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("doctor_community_comment")
public class DoctorCommunityComment extends BaseEntity {

    private Long postId;
    private Long doctorId;
    private String content;
}
