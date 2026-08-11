package com.jieqi.yangyang.module.community;

import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.community.dto.AddCommentRequest;
import com.jieqi.yangyang.module.community.dto.CreatePostRequest;
import com.jieqi.yangyang.module.community.entity.DoctorCommunityComment;
import com.jieqi.yangyang.module.community.entity.DoctorCommunityPost;
import com.jieqi.yangyang.module.community.vo.PostDetailVO;
import com.jieqi.yangyang.module.community.vo.PostVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "医生社区")
@RestController
@RequestMapping("/api/community")
@PreAuthorize("hasRole('DOCTOR')")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService service;

    @Operation(summary = "帖子列表（可按节气筛选）")
    @GetMapping("/posts")
    public Result<PageResult<PostVO>> posts(
            @RequestParam(required = false) Long termId,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.ok(service.listPosts(termId, page, size));
    }

    @Operation(summary = "帖子详情")
    @GetMapping("/posts/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.ok(service.detail(id));
    }

    @Operation(summary = "发帖")
    @PostMapping("/posts")
    public Result<DoctorCommunityPost> create(@Valid @RequestBody CreatePostRequest req) {
        return Result.ok(service.createPost(req));
    }

    @Operation(summary = "评论")
    @PostMapping("/posts/{id}/comments")
    public Result<DoctorCommunityComment> comment(@PathVariable Long id,
                                                  @Valid @RequestBody AddCommentRequest req) {
        return Result.ok(service.comment(id, req));
    }

    @Operation(summary = "删除帖子（仅作者）")
    @DeleteMapping("/posts/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        service.deletePost(id);
        return Result.ok();
    }
}
