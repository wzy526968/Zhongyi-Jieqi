package com.jieqi.yangyang.module.recommend.vo;

import com.jieqi.yangyang.module.recommend.vo.RuleVO;
import com.jieqi.yangyang.module.solarterm.vo.SolarTermDetailVO;
import com.jieqi.yangyang.module.weather.vo.WeatherVO;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 三维推荐结果 */
@Data
public class RecommendVO {

    private SolarTermDetailVO term;
    private WeatherVO weather;
    /** 体质（PINGHE 表示未测默认） */
    private String constitution;
    private String constitutionName;
    /** 预警信息 */
    private List<WeatherWarningVO> warnings;
    /** 按建议类型分组：CLOTHING/DIET/ACUPOINT/ROUTINE/EXERCISE/TRAVEL */
    private Map<String, List<RuleVO>> groups = new LinkedHashMap<>();
}
