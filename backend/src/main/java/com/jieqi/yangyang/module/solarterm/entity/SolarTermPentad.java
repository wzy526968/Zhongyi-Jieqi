package com.jieqi.yangyang.module.solarterm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 三候物候表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("solar_term_pentad")
public class SolarTermPentad extends BaseEntity {

    private Long termId;
    private Integer seq;
    private String name;
    private String description;
    private String climateRelation;
}
