package com.jieqi.yangyang.module.knowledge.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/** 用药禁忌冲突 */
@Data
@AllArgsConstructor
public class ConflictWarningVO {

    private String herbA;
    private String herbB;
    private String ruleType;
    private String description;
}
