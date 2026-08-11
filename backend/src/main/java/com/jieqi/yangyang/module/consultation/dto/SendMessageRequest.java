package com.jieqi.yangyang.module.consultation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 发送消息请求 */
@Data
public class SendMessageRequest {

    /** TEXT/IMAGE */
    @NotBlank(message = "消息类型不能为空")
    private String msgType;

    @NotBlank(message = "消息内容不能为空")
    private String content;
}
