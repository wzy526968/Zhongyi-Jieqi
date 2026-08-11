package com.jieqi.yangyang.module.solarterm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.module.solarterm.entity.SolarTerm;
import com.jieqi.yangyang.module.solarterm.entity.SolarTermCalendar;
import com.jieqi.yangyang.module.solarterm.entity.SolarTermPentad;
import com.jieqi.yangyang.module.solarterm.mapper.SolarTermCalendarMapper;
import com.jieqi.yangyang.module.solarterm.mapper.SolarTermMapper;
import com.jieqi.yangyang.module.solarterm.mapper.SolarTermPentadMapper;
import com.jieqi.yangyang.module.solarterm.vo.SolarTermDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SolarTermService {

    private final SolarTermMapper termMapper;
    private final SolarTermPentadMapper pentadMapper;
    private final SolarTermCalendarMapper calendarMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public List<SolarTerm> listAll() {
        return termMapper.selectList(new LambdaQueryWrapper<SolarTerm>()
                .orderByAsc(SolarTerm::getOrderNo));
    }

    public SolarTermDetailVO detail(Long id) {
        SolarTerm term = termMapper.selectById(id);
        if (term == null) {
            throw new BizException(404, "节气不存在");
        }
        List<SolarTermPentad> pentads = pentadMapper.selectList(
                new LambdaQueryWrapper<SolarTermPentad>()
                        .eq(SolarTermPentad::getTermId, id)
                        .orderByAsc(SolarTermPentad::getSeq));
        SolarTermDetailVO vo = new SolarTermDetailVO();
        vo.setTerm(term);
        vo.setPentads(pentads);
        return vo;
    }

    /** 当前节气（含开始/结束日期），Redis 缓存 24h */
    public SolarTermDetailVO current() {
        return current((LocalDate) null);
    }

    /** 当前节气（含开始/结束日期），Redis 缓存 24h；date 非空 → 按指定日期查（切日期演示用） */
    public SolarTermDetailVO current(String date) {
        return current(parseDate(date));
    }

    /** 当前节气（含开始/结束日期），Redis 缓存 24h */
    public SolarTermDetailVO current(LocalDate day) {
        LocalDate today = day == null ? LocalDate.now() : day;
        String cacheKey = "solarterm:current:" + today;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof SolarTermDetailVO vo) {
            return vo;
        }
        SolarTermCalendar cal = calendarMapper.selectOne(new LambdaQueryWrapper<SolarTermCalendar>()
                .le(SolarTermCalendar::getStartDate, today)
                .ge(SolarTermCalendar::getEndDate, today)
                .last("LIMIT 1"));
        if (cal == null) {
            // 超出日历范围回退：按当年立春推算，简单取整年
            int year = today.getYear();
            cal = calendarMapper.selectOne(new LambdaQueryWrapper<SolarTermCalendar>()
                    .eq(SolarTermCalendar::getYear, year)
                    .orderByAsc(SolarTermCalendar::getStartDate)
                    .last("LIMIT 1"));
        }
        if (cal == null) {
            throw new BizException(404, "节气历数据缺失");
        }
        SolarTermDetailVO vo = detail(cal.getTermId());
        vo.setStartDate(cal.getStartDate());
        vo.setEndDate(cal.getEndDate());
        redisTemplate.opsForValue().set(cacheKey, vo, 24, TimeUnit.HOURS);
        return vo;
    }

    /** 解析 yyyy-MM-dd；null/空/非法 → null（回退今天） */
    private LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** 指定年份节气历 */
    public List<SolarTermCalendar> yearCalendar(int year) {
        return calendarMapper.selectList(new LambdaQueryWrapper<SolarTermCalendar>()
                .eq(SolarTermCalendar::getYear, year)
                .orderByAsc(SolarTermCalendar::getStartDate));
    }
}
