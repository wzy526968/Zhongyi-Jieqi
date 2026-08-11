package com.jieqi.yangyang.module.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 三维养生匹配规则表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tcm_recommend_rule")
public class TcmRecommendRule extends BaseEntity {

    private Long termId;
    private String constitution;
    /** JSON 天气条件 */
    private String weatherCondition;
    private String adviceType;
    private Integer priority;
    /** JSON 建议内容 */
    private String content;
    private Integer enabled;
}
