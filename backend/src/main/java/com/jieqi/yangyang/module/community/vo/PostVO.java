package com.jieqi.yangyang.module.community.vo;

import com.jieqi.yangyang.module.community.entity.DoctorCommunityPost;
import lombok.Data;

/** 帖子 VO（含作者昵称/头像/职称） */
@Data
public class PostVO {

    private DoctorCommunityPost post;
    private String authorName;
    private String authorAvatar;
    private String authorTitle;
}
