package com.jieqi.yangyang.module.constitution.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/** 用户体质表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_constitution")
public class UserConstitution extends BaseEntity {

    private Long userId;
    private LocalDate testDate;
    private String constitutionType;
    /** JSON 九种体质得分 */
    private String scores;
    private String summary;
}
