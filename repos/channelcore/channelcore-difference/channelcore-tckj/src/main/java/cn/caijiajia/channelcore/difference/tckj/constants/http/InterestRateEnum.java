package cn.caijiajia.channelcore.difference.tckj.constants.http;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 17:54
 */
@Getter
@AllArgsConstructor
public enum InterestRateEnum {

    DAY_INTEREST_RATE( "日利率"),
    MONTH_INTEREST_RATE( "月利率"),
    YEAR_INTEREST_RATE( "贷款年利率"),
    COMPREHENSIVE_YEAR_INTEREST_RATE( "综合年化利率"),
    ;

    private String desc;

}
