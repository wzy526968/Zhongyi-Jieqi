package com.jieqi.yangyang.module.community;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.enums.Role;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.auth.mapper.DoctorProfileMapper;
import com.jieqi.yangyang.module.auth.mapper.SysUserMapper;
import com.jieqi.yangyang.module.community.dto.AddCommentRequest;
import com.jieqi.yangyang.module.community.dto.CreatePostRequest;
import com.jieqi.yangyang.module.community.entity.DoctorCommunityComment;
import com.jieqi.yangyang.module.community.entity.DoctorCommunityPost;
import com.jieqi.yangyang.module.community.mapper.DoctorCommunityCommentMapper;
import com.jieqi.yangyang.module.community.mapper.DoctorCommunityPostMapper;
import com.jieqi.yangyang.module.community.vo.PostDetailVO;
import com.jieqi.yangyang.module.community.vo.PostVO;
import com.jieqi.yangyang.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 医生社区（医生专属） */
@Service
@RequiredArgsConstructor
public class CommunityService {

    private final DoctorCommunityPostMapper postMapper;
    private final DoctorCommunityCommentMapper commentMapper;
    private final SysUserMapper userMapper;
    private final DoctorProfileMapper doctorProfileMapper;

    /** 帖子列表（可按节气筛选） */
    public PageResult<PostVO> listPosts(Long termId, Long page, Long size) {
        LambdaQueryWrapper<DoctorCommunityPost> qw = new LambdaQueryWrapper<DoctorCommunityPost>()
                .eq(DoctorCommunityPost::getStatus, 1);
        if (termId != null) {
            qw.eq(DoctorCommunityPost::getTermId, termId);
        }
        qw.orderByDesc(DoctorCommunityPost::getId);
        Page<DoctorCommunityPost> p = postMapper.selectPage(new Page<>(page, size), qw);
        List<PostVO> vos = p.getRecords().stream().map(this::toPostVO).toList();
        return new PageResult<>(p.getTotal(), p.getCurrent(), p.getSize(), vos);
    }

    /** 帖子详情（浏览量+1，含评论） */
    @Transactional
    public PostDetailVO detail(Long id) {
        DoctorCommunityPost post = postMapper.selectById(id);
        if (post == null) {
            throw new BizException(404, "帖子不存在");
        }
        postMapper.update(null, new LambdaUpdateWrapper<DoctorCommunityPost>()
                .eq(DoctorCommunityPost::getId, id)
                .setSql("view_count = view_count + 1"));
        PostDetailVO vo = new PostDetailVO();
        fillAuthor(vo, post);
        vo.setComments(commentMapper.selectList(new LambdaQueryWrapper<DoctorCommunityComment>()
                .eq(DoctorCommunityComment::getPostId, id)
                .orderByAsc(DoctorCommunityComment::getId)));
        return vo;
    }

    /** 发帖 */
    public DoctorCommunityPost createPost(CreatePostRequest req) {
        Long doctorId = requireDoctor();
        DoctorCommunityPost post = new DoctorCommunityPost();
        post.setDoctorId(doctorId);
        post.setTitle(req.getTitle());
        post.setTermId(req.getTermId());
        post.setCaseDesc(req.getCaseDesc());
        post.setTreatment(req.getTreatment());
        post.setExperiencePrescription(req.getExperiencePrescription());
        post.setStatus(1);
        post.setViewCount(0);
        post.setCommentCount(0);
        postMapper.insert(post);
        return post;
    }

    /** 评论 */
    @Transactional
    public DoctorCommunityComment comment(Long postId, AddCommentRequest req) {
        Long doctorId = requireDoctor();
        DoctorCommunityPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BizException(404, "帖子不存在");
        }
        DoctorCommunityComment comment = new DoctorCommunityComment();
        comment.setPostId(postId);
        comment.setDoctorId(doctorId);
        comment.setContent(req.getContent());
        commentMapper.insert(comment);
        postMapper.update(null, new LambdaUpdateWrapper<DoctorCommunityPost>()
                .eq(DoctorCommunityPost::getId, postId)
                .setSql("comment_count = comment_count + 1"));
        return comment;
    }

    /** 删除帖子（仅作者） */
    public void deletePost(Long id) {
        Long doctorId = requireDoctor();
        DoctorCommunityPost post = postMapper.selectById(id);
        if (post == null) {
            throw new BizException(404, "帖子不存在");
        }
        if (!doctorId.equals(post.getDoctorId())) {
            throw new BizException(403, "只能删除自己的帖子");
        }
        postMapper.deleteById(id);
    }

    // ---------- 私有 ----------

    /** 三层防护第三层：Service 层校验医生角色 */
    private Long requireDoctor() {
        Long userId = SecurityUtils.currentUserId();
        if (userId == null || !SecurityUtils.hasRole(Role.DOCTOR.name())) {
            throw new BizException(403, "仅认证医生可操作");
        }
        return userId;
    }

    private PostVO toPostVO(DoctorCommunityPost post) {
        PostVO vo = new PostVO();
        fillAuthor(vo, post);
        return vo;
    }

    private void fillAuthor(PostVO vo, DoctorCommunityPost post) {
        vo.setPost(post);
        SysUser author = userMapper.selectById(post.getDoctorId());
        if (author != null) {
            vo.setAuthorName(author.getNickname());
            vo.setAuthorAvatar(author.getAvatar());
        }
        DoctorProfile profile = doctorProfileMapper.selectOne(new LambdaQueryWrapper<DoctorProfile>()
                .eq(DoctorProfile::getUserId, post.getDoctorId()));
        if (profile != null) {
            vo.setAuthorTitle(profile.getTitle());
        }
    }
}
