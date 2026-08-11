package com.jieqi.yangyang.module.community.vo;

import com.jieqi.yangyang.module.community.entity.DoctorCommunityComment;
import lombok.Data;

import java.util.List;

/** 帖子详情 VO（含作者信息 + 评论列表） */
@Data
public class PostDetailVO extends PostVO {

    private List<DoctorCommunityComment> comments;
}
