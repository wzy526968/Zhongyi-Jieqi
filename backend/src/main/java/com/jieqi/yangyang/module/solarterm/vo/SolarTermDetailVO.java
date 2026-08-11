package com.jieqi.yangyang.module.solarterm.vo;

import com.jieqi.yangyang.module.solarterm.entity.SolarTerm;
import com.jieqi.yangyang.module.solarterm.entity.SolarTermPentad;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** 节气详情（含三候与日历区间） */
@Data
public class SolarTermDetailVO {

    private SolarTerm term;
    private List<SolarTermPentad> pentads;
    private LocalDate startDate;
    private LocalDate endDate;
}
