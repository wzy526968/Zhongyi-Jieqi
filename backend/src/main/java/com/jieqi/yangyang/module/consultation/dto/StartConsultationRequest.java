package com.jieqi.yangyang.module.consultation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 发起问诊请求 */
@Data
public class StartConsultationRequest {

    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    /** TEXT/VIDEO */
    @NotBlank(message = "问诊类型不能为空")
    private String type;

    @NotBlank(message = "症状描述不能为空")
    private String symptom;
}
