package com.jieqi.yangyang.module.usercenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 五行打卡请求 */
@Data
public class CheckInRequest {

    /** 木/火/土/金/水 */
    @NotBlank(message = "五行不能为空")
    private String element;

    private String emotion;

    @Size(max = 200, message = "备注过长")
    private String note;
}
