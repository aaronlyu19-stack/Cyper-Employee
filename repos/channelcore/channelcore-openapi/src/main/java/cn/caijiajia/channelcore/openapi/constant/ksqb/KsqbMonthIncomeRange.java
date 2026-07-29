package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 月收入范围
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbMonthIncomeRange {
    NO_STABLE_INCOME("无稳定收入"),
    UNDER_3000("3000以下"),
    RANGE_3000_5000("3000-5000"),
    RANGE_5000_10000("5000-10000"),
    RANGE_10000_20000("10000-20000"),
    RANGE_20000_30000("20000-30000"),
    ABOVE_30000("30000以上"),
    ;

    private String desc;

}
