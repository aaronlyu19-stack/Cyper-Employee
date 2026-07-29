package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * @Author: Qin Ling
 * @Description: 费率信息
 * @Date:Create：in 2020/4/24 18:51
 */

@EnumInfo({
        "DayRate|日利率",
        "MonthRate|月利率",
        "YearRate|年利率"
})
public enum RateType {

    /**
     * 日利率
     */
    DayRate,
    /**
     * 月利率
     */
    MonthRate,
    /**
     * 年利率
     */
    YearRate;
}
