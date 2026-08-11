package com.jieqi.yangyang.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jieqi.yangyang.common.SolarTermCalculator;
import com.jieqi.yangyang.common.enums.ReviewStatus;
import com.jieqi.yangyang.common.enums.Role;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.auth.mapper.DoctorProfileMapper;
import com.jieqi.yangyang.module.auth.mapper.SysUserMapper;
import com.jieqi.yangyang.module.constitution.mapper.ConstitutionQuestionMapper;
import com.jieqi.yangyang.module.recommend.mapper.TcmRecommendRuleMapper;
import com.jieqi.yangyang.module.solarterm.entity.SolarTermCalendar;
import com.jieqi.yangyang.module.solarterm.mapper.SolarTermCalendarMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

import java.time.LocalDate;

/** 启动初始化：演示账号 + 百年节气历（表为空时） */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper userMapper;
    private final DoctorProfileMapper doctorProfileMapper;
    private final SolarTermCalendarMapper calendarMapper;
    private final TcmRecommendRuleMapper ruleMapper;
    private final ConstitutionQuestionMapper questionMapper;
    private final PasswordEncoder passwordEncoder;
    private final DataSource dataSource;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        initDemoUsers();
        initCalendar();
        initRecommendRules();
        initConstitutionQuestions();
    }

    private void initDemoUsers() {
        Long count = userMapper.selectCount(null);
        if (count > 0) {
            return;
        }
        log.info("初始化演示账号 admin / doctor1 / user1 (密码均为 123456)");
        // 管理员
        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setNickname("系统管理员");
        admin.setRole(Role.ADMIN);
        admin.setStatus(1);
        userMapper.insert(admin);

        // 认证医生（审核通过）
        SysUser doctor = new SysUser();
        doctor.setUsername("doctor1");
        doctor.setPassword(passwordEncoder.encode("123456"));
        doctor.setNickname("王大夫");
        doctor.setRole(Role.DOCTOR);
        doctor.setStatus(1);
        userMapper.insert(doctor);
        DoctorProfile profile = new DoctorProfile();
        profile.setUserId(doctor.getId());
        profile.setRealName("王守仁");
        profile.setTitle("副主任医师");
        profile.setHospital("京城中医院");
        profile.setDept("治未病科");
        profile.setSpecialty("节气养生、慢性病调理、亚健康中医体质辨识");
        profile.setReviewStatus(ReviewStatus.APPROVED);
        doctorProfileMapper.insert(profile);

        // 普通用户
        SysUser user = new SysUser();
        user.setUsername("user1");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setNickname("小养同学");
        user.setPhone("13800138000");
        user.setRole(Role.USER);
        user.setStatus(1);
        userMapper.insert(user);

        log.info("演示账号创建完成");
    }

    private void initCalendar() {
        Long count = calendarMapper.selectCount(null);
        if (count > 0) {
            return;
        }
        log.info("生成 2024-2099 节气历...");
        int year = 2024;
        int endYear = 2099;
        LocalDate[][] terms = new LocalDate[endYear - year + 1][24];
        for (int y = year; y <= endYear; y++) {
            terms[y - year] = SolarTermCalculator.termsOfYear(y);
        }
        for (int i = 0; i < terms.length; i++) {
            int y = year + i;
            for (int n = 0; n < 24; n++) {
                LocalDate start = terms[i][n];
                LocalDate end;
                if (n < 23) {
                    end = terms[i][n + 1].minusDays(1);
                } else if (i + 1 < terms.length) {
                    // 大寒 → 次年立春前一天
                    end = terms[i + 1][0].minusDays(1);
                } else {
                    // 最后一年的最后一行：手动推算下一年立春
                    end = SolarTermCalculator.termsOfYear(y + 1)[0].minusDays(1);
                }
                SolarTermCalendar cal = new SolarTermCalendar();
                cal.setTermId((long) (n + 1));
                cal.setYear(y);
                cal.setStartDate(start);
                cal.setEndDate(end);
                calendarMapper.insert(cal);
            }
        }
        log.info("节气历生成完成：{} 年 × 24 节气", terms.length);
    }

    /**
     * 养生规则表无唯一键，若走 spring.sql.init 每次启动重插会翻倍。
     * 因此从 data-locations 移出，改为空表才填充一次。
     */
    private void initRecommendRules() {
        Long count = ruleMapper.selectCount(null);
        if (count > 0) {
            return;
        }
        log.info("初始化养生规则库...");
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(
                new ClassPathResource("db/data-rules.sql"));
        populator.execute(dataSource);
        log.info("养生规则库初始化完成");
    }

    /**
     * 体质自测题同规则表：无唯一键 + mode:always 会每次启动翻倍。
     * 因此从 data.sql 移出，改为空表才填充一次。
     */
    private void initConstitutionQuestions() {
        Long count = questionMapper.selectCount(null);
        if (count > 0) {
            return;
        }
        log.info("初始化体质自测题库...");
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(
                new ClassPathResource("db/data-constitution.sql"));
        populator.execute(dataSource);
        log.info("体质自测题库初始化完成");
    }
}
