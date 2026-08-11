package com.jieqi.yangyang.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * 节气交节日期计算器（太阳视黄经法）
 * 低精度太阳位置算法（Meeus），黄经精度约 ±0.01°，对应时间误差约 ±6 分钟，
 * 对"按天判定节气"完全足够。生成百年节气历（2024-2099）。
 */
public final class SolarTermCalculator {

    private SolarTermCalculator() {
    }

    /** 计算儒略日 JD 处的太阳视黄经（0-360°） */
    static double sunLongitude(double jd) {
        double t = (jd - 2451545.0) / 36525.0;
        double l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t;   // 平黄经
        double m = 357.52911 + 35999.05029 * t - 0.0001537 * t * t;    // 平近点角
        double mr = Math.toRadians(m);
        double c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * Math.sin(mr)
                + (0.019993 - 0.000101 * t) * Math.sin(2 * mr)
                + 0.000289 * Math.sin(3 * mr);                         // 中心差
        return normalize360(l0 + c);
    }

    private static double normalize360(double deg) {
        deg %= 360.0;
        return deg < 0 ? deg + 360.0 : deg;
    }

    /** 给定日期转儒略日 */
    private static double toJulianDay(int year, int month, int day) {
        int a = (14 - month) / 12;
        int y = year + 4800 - a;
        int m = month + 12 * a - 3;
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045.5;
    }

    /**
     * 二分法求某年黄经 target 的交节儒略日。
     * 节气序列从立春（黄经 315°）开始：n=0 立春 → (n+21)%24 * 15°
     */
    private static double findTermJd(int year, int n) {
        double start = toJulianDay(year, 1, 1) - 1;
        double end = toJulianDay(year, 1, 1) + 370;
        double target = ((n + 21) % 24) * 15.0;
        double lonStart = sunLongitude(start);
        while (end - start > 0.0001) {   // ~8 秒精度
            double mid = (start + end) / 2;
            double lonMid = sunLongitude(mid);
            double dMid = normalize360(lonMid - lonStart);
            double dTgt = normalize360(target - lonStart);
            if (dMid < dTgt) {
                start = mid;
            } else {
                end = mid;
            }
        }
        return (start + end) / 2;
    }

    /** 交节 JD 转北京时间日期 */
    private static LocalDate jdToCstDate(double jd) {
        long epochMillis = (long) ((jd - 2440587.5) * 86400_000);
        LocalDateTime utc = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
        return utc.plusHours(8).toLocalDate();   // 北京时间 = UTC+8
    }

    /** 计算某年所有 24 节气的交节日期（北京时区），下标 0-23 对应立春起 */
    public static LocalDate[] termsOfYear(int year) {
        LocalDate[] dates = new LocalDate[24];
        for (int n = 0; n < 24; n++) {
            LocalDate d = jdToCstDate(findTermJd(year, n));
            // 小寒/大寒（黄经 285°/300°）交节在 1 月，二分搜索会先命中当年 1 月初，
            // 破坏"立春→次年大寒"的单调序列；回退为取次年同序交节日
            if (n > 0 && !d.isAfter(dates[n - 1])) {
                d = jdToCstDate(findTermJd(year + 1, n));
            }
            dates[n] = d;
        }
        return dates;
    }
}
