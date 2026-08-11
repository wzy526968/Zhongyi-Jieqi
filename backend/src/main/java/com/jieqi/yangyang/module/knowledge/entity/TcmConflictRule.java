package com.jieqi.yangyang.module.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 十八反十九畏禁忌规则表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tcm_conflict_rule")
public class TcmConflictRule extends BaseEntity {

    private String groupA;
    private String groupB;
    private String ruleType;
    private String description;
    private String source;
}
