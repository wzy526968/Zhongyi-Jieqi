package com.jieqi.yangyang.module.usercenter;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.enums.ConstitutionType;
import com.jieqi.yangyang.common.enums.ReviewStatus;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.auth.mapper.DoctorProfileMapper;
import com.jieqi.yangyang.module.auth.mapper.SysUserMapper;
import com.jieqi.yangyang.module.constitution.entity.UserConstitution;
import com.jieqi.yangyang.module.constitution.mapper.UserConstitutionMapper;
import com.jieqi.yangyang.module.prescription.PrescriptionService;
import com.jieqi.yangyang.module.prescription.entity.Prescription;
import com.jieqi.yangyang.module.usercenter.dto.CheckInRequest;
import com.jieqi.yangyang.module.usercenter.dto.RegisterDoctorRequest;
import com.jieqi.yangyang.module.usercenter.dto.UpdateProfileRequest;
import com.jieqi.yangyang.module.usercenter.entity.UserCheckIn;
import com.jieqi.yangyang.module.usercenter.mapper.UserCheckInMapper;
import com.jieqi.yangyang.module.usercenter.vo.CheckInStatsVO;
import com.jieqi.yangyang.module.usercenter.vo.UserProfileVO;
import com.jieqi.yangyang.security.LoginUser;
import com.jieqi.yangyang.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 个人中心 */
@Service
@RequiredArgsConstructor
public class UserCenterService {

    private final SysUserMapper userMapper;
    private final DoctorProfileMapper doctorProfileMapper;
    private final UserConstitutionMapper constitutionMapper;
    private final UserCheckInMapper checkInMapper;
    private final PrescriptionService prescriptionService;

    private static final List<String> ELEMENTS = List.of("木", "火", "土", "金", "水");

    /** 当前用户资料 + 医生资料 + 体质 */
    public UserProfileVO profile() {
        Long userId = currentUserId();
        UserProfileVO vo = new UserProfileVO();
        vo.setUser(userMapper.selectById(userId));
        DoctorProfile profile = doctorProfileMapper.selectOne(new LambdaQueryWrapper<DoctorProfile>()
                .eq(DoctorProfile::getUserId, userId));
        vo.setDoctorProfile(profile);
        UserConstitution latest = constitutionMapper.selectOne(
                new LambdaQueryWrapper<UserConstitution>()
                        .eq(UserConstitution::getUserId, userId)
                        .orderByDesc(UserConstitution::getTestDate)
                        .last("LIMIT 1"));
        if (latest != null) {
            vo.setConstitutionType(latest.getConstitutionType());
            try {
                vo.setConstitutionName(ConstitutionType.valueOf(latest.getConstitutionType()).getDesc());
            } catch (Exception ignored) {
            }
        }
        return vo;
    }

    /** 更新昵称/头像/手机号 */
    public SysUser updateProfile(UpdateProfileRequest req) {
        Long userId = currentUserId();
        SysUser user = userMapper.selectById(userId);
        if (req.getNickname() != null) {
            user.setNickname(req.getNickname());
        }
        if (req.getAvatar() != null) {
            user.setAvatar(req.getAvatar());
        }
        if (req.getPhone() != null) {
            user.setPhone(req.getPhone());
        }
        userMapper.updateById(user);
        return user;
    }

    /** 五行打卡 */
    @Transactional
    public UserCheckIn checkIn(CheckInRequest req) {
        Long userId = currentUserId();
        LocalDate today = LocalDate.now();
        Long exists = checkInMapper.selectCount(new LambdaQueryWrapper<UserCheckIn>()
                .eq(UserCheckIn::getUserId, userId)
                .eq(UserCheckIn::getCheckDate, today));
        if (exists > 0) {
            throw new BizException(400, "今日已打卡");
        }
        if (!ELEMENTS.contains(req.getElement())) {
            throw new BizException(400, "五行取值应为 木/火/土/金/水");
        }
        UserCheckIn record = new UserCheckIn();
        record.setUserId(userId);
        record.setCheckDate(today);
        record.setElement(req.getElement());
        record.setEmotion(req.getEmotion());
        record.setNote(req.getNote());
        checkInMapper.insert(record);
        return record;
    }

    /** 本月打卡列表（五行打卡地图） */
    public List<UserCheckIn> checkInMonth(int year, int month) {
        Long userId = currentUserId();
        YearMonth ym = YearMonth.of(year, month);
        return checkInMapper.selectList(new LambdaQueryWrapper<UserCheckIn>()
                .eq(UserCheckIn::getUserId, userId)
                .ge(UserCheckIn::getCheckDate, ym.atDay(1))
                .le(UserCheckIn::getCheckDate, ym.atEndOfMonth())
                .orderByAsc(UserCheckIn::getCheckDate));
    }

    /** 打卡统计 */
    public CheckInStatsVO checkInStats() {
        Long userId = currentUserId();
        List<UserCheckIn> all = checkInMapper.selectList(new LambdaQueryWrapper<UserCheckIn>()
                .eq(UserCheckIn::getUserId, userId));
        CheckInStatsVO vo = new CheckInStatsVO();
        vo.setTotalDays(all.size());
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String e : ELEMENTS) {
            counts.put(e, 0L);
        }
        for (UserCheckIn record : all) {
            if (record.getElement() != null) {
                counts.merge(record.getElement(), 1L, Long::sum);
            }
        }
        vo.setElementCounts(counts);
        return vo;
    }

    /** 我的历史体质测试 */
    public List<UserConstitution> constitutions() {
        Long userId = currentUserId();
        return constitutionMapper.selectList(new LambdaQueryWrapper<UserConstitution>()
                .eq(UserConstitution::getUserId, userId)
                .orderByDesc(UserConstitution::getTestDate));
    }

    /** 我的处方列表（复用处方模块） */
    public PageResult<Prescription> prescriptions(Long page, Long size) {
        return prescriptionService.mine(page, size);
    }

    /** 申请成为医生 */
    @Transactional
    public DoctorProfile registerDoctor(RegisterDoctorRequest req) {
        Long userId = currentUserId();
        DoctorProfile exists = doctorProfileMapper.selectOne(new LambdaQueryWrapper<DoctorProfile>()
                .eq(DoctorProfile::getUserId, userId));
        if (exists != null) {
            throw new BizException(400, "已提交过医生申请");
        }
        DoctorProfile profile = new DoctorProfile();
        profile.setUserId(userId);
        profile.setRealName(req.getRealName());
        profile.setTitle(req.getTitle());
        profile.setHospital(req.getHospital());
        profile.setDept(req.getDept());
        profile.setSpecialty(req.getSpecialty());
        profile.setReviewStatus(ReviewStatus.PENDING);
        doctorProfileMapper.insert(profile);
        return profile;
    }

    /** 我的医生认证状态 */
    public DoctorProfile doctorStatus() {
        Long userId = currentUserId();
        return doctorProfileMapper.selectOne(new LambdaQueryWrapper<DoctorProfile>()
                .eq(DoctorProfile::getUserId, userId));
    }

    private Long currentUserId() {
        Long userId = SecurityUtils.currentUserId();
        if (userId == null) {
            throw new BizException(401, "未登录");
        }
        return userId;
    }
}
