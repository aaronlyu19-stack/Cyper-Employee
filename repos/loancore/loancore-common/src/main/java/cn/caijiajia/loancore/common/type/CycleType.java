package cn.caijiajia.loancore.common.type;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账单周期类型
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum CycleType {

    /**
     * 天 Day
     */
    D(RatePeriod.D),
    /**
     * 月 Month
     */
    M(RatePeriod.M),
    /**
     * 年
     */
    Y(RatePeriod.Y),
    /**
     * 按月实际天数
     */
    A(RatePeriod.D),
    ;

    /**
     * 利率计量期限
     */
    private final RatePeriod ratePeriod;
}
