package com.jieqi.yangyang.module.constitution.vo;

import lombok.Data;

import java.util.Map;

/** 自测结果 */
@Data
public class ConstitutionResultVO {

    private String constitutionType;
    private String constitutionName;
    private Map<String, Integer> scores;
    private String summary;
}
