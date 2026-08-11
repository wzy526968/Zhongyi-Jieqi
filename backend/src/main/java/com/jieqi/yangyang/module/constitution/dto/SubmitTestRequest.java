package com.jieqi.yangyang.module.constitution.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** 体质自测提交 */
@Data
public class SubmitTestRequest {

    @NotEmpty(message = "答案不能为空")
    private List<Answer> answers;

    @Data
    public static class Answer {
        private Long questionId;
        /** 0=选A 1=选B */
        private Integer option;
    }
}
