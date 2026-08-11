package com.jieqi.yangyang.module.recommend.vo;

import lombok.Data;

import java.util.List;

/** 单条建议 */
@Data
public class RuleVO {

    private Long ruleId;
    private String adviceType;
    private String title;
    private List<String> items;
    private String tip;
}
