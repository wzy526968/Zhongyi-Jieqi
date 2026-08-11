package com.jieqi.yangyang.module.prescription;

import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.module.knowledge.vo.ConflictWarningVO;
import lombok.Getter;

import java.util.List;

/** 处方用药禁忌未确认异常：携带冲突明细，由全局异常处理器返回 400 + 明细 */
@Getter
public class ConflictCheckException extends BizException {

    private final List<ConflictWarningVO> warnings;

    public ConflictCheckException(List<ConflictWarningVO> warnings) {
        super(400, "处方存在用药禁忌，请确认后再提交");
        this.warnings = warnings;
    }
}
