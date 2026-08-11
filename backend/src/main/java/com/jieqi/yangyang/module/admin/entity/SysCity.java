package com.jieqi.yangyang.module.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 城市表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_city")
public class SysCity extends BaseEntity {

    private String cityCode;
    private String name;
    private String pinyin;
    private String province;
}
