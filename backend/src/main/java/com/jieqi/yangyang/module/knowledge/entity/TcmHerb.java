package com.jieqi.yangyang.module.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jieqi.yangyang.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 中药材知识库表 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tcm_herb")
public class TcmHerb extends BaseEntity {

    private String name;
    private String pinyin;
    private String initials;
    private String aliases;
    private String property;
    private String flavor;
    private String meridian;
    private String efficacy;
    private String indications;
    private String contraindication;
    private Integer edible;
    private String conflictGroups;
    private String source;
    private String category;
    private String modernResearch;
    private String usageDosage;
    private String dietaryTaboos;
    private String dietaryPairing;
    private String culturalStory;
    private String safetyTips;
    private String edibleNote;
    private Integer favoritesCount;
}
