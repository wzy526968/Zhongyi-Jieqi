package com.jieqi.yangyang.module.prescription.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 医生开方请求 */
@Data
public class CreatePrescriptionRequest {

    @NotNull(message = "问诊单ID不能为空")
    private Long orderId;

    /** TCM/DIET/WELLNESS */
    @NotBlank(message = "处方类型不能为空")
    private String type;

    private String title;
    private String diagnosis;
    private String guidance;
    private String decoctionMethod;

    @Valid
    @NotEmpty(message = "处方条目不能为空")
    private List<Item> items;

    /** 引用的药膳 id */
    private List<Long> recipeIds;

    /** 已确认的冲突 id（对应 checkConflict 返回的条目） */
    private List<Long> confirmConflictIds;

    @Data
    public static class Item {
        @NotNull(message = "药材ID不能为空")
        private Long herbId;
        private String dosage;
        private String unit;
        private String note;
    }
}
