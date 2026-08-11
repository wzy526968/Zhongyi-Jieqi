package com.jieqi.yangyang.module.prescription.vo;

import com.jieqi.yangyang.module.knowledge.entity.TcmDietRecipe;
import com.jieqi.yangyang.module.knowledge.vo.ConflictWarningVO;
import com.jieqi.yangyang.module.prescription.entity.Prescription;
import com.jieqi.yangyang.module.prescription.entity.PrescriptionItem;
import lombok.Data;

import java.util.List;

/** 处方详情 */
@Data
public class PrescriptionDetailVO {

    private Prescription prescription;
    private List<PrescriptionItem> items;
    /** 引用的药膳 */
    private List<TcmDietRecipe> recipes;
    /** 已确认的禁忌（反序列化自 conflict_warnings） */
    private List<ConflictWarningVO> conflictWarnings;
}
