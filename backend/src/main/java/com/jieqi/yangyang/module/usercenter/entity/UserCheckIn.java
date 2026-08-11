package com.jieqi.yangyang.module.usercenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/** 用户五行打卡表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_check_in")
public class UserCheckIn extends BaseEntity {

    private Long userId;
    private LocalDate checkDate;
    /** 五行：木/火/土/金/水 */
    private String element;
    private String emotion;
    private String note;
}
