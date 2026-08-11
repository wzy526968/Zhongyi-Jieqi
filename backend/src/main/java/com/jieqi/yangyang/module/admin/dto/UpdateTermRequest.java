package com.jieqi.yangyang.module.admin.dto;

import lombok.Data;

/** 节气维护请求（仅更新文化字段） */
@Data
public class UpdateTermRequest {

    private String intro;
    private String origin;
    private String poem;
    private String themeColors;
    private String iconName;
}
