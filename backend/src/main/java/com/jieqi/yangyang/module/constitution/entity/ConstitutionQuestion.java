package com.jieqi.yangyang.module.constitution.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 体质自测题目表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("constitution_question")
public class ConstitutionQuestion extends BaseEntity {

    private String qType;
    private String question;
    private String optionA;
    private Integer scoreA;
    private String optionB;
    private Integer scoreB;
}
