package com.jieqi.yangyang.module.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 发帖请求 */
@Data
public class CreatePostRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题过长")
    private String title;

    private Long termId;
    private String caseDesc;
    private String treatment;
    private String experiencePrescription;
}
