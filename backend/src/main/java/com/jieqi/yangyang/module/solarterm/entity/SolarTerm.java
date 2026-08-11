package com.jieqi.yangyang.module.solarterm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 二十四节气文化表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("solar_term")
public class SolarTerm extends BaseEntity {

    private String termKey;
    private String name;
    private Integer orderNo;
    /** SPRING/SUMMER/AUTUMN/WINTER */
    private String season;
    private String monthSpan;
    private String intro;
    private String origin;
    private String poem;
    private String custom;
    /** 历史文化：渊源/祭祀演变/得名传说/文学意象 */
    private String history;
    /** 民俗活动详情（换行分隔条目） */
    private String customDetail;
    /** 顺时养生要义（起居/饮食/情志运动） */
    private String healthTips;
    /** JSON 主题色板 */
    private String themeColors;
    private String iconName;
}
