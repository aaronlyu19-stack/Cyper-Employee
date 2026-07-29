package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 利率计量期限
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum RatePeriod {

    /**
     * 年 Year
     */
    Y(365, 360),

    /**
     * 月 Month
     */
    M(31, 30),

    /**
     * 日 Day
     */
    D(1, 1);

    /**
     * 最大计算天数
     */
    private final int big;
    /**
     * 最小计算天数
     */
    private final int small;

}
