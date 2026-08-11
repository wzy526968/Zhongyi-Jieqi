package com.jieqi.yangyang.module.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 医生社区帖子表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("doctor_community_post")
public class DoctorCommunityPost extends BaseEntity {

    private Long doctorId;
    private String title;
    private Long termId;
    private String caseDesc;
    private String treatment;
    private String experiencePrescription;
    /** 1正常 0隐藏 */
    private Integer status;
    private Integer viewCount;
    private Integer commentCount;
}
