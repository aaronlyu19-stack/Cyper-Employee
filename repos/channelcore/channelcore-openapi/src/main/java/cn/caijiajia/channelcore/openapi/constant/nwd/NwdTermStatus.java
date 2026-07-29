
package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 你我贷分期状态
 */
@Getter
@AllArgsConstructor
public enum NwdTermStatus {
    /**
     * 当期已结清
     */
    PAY_OFF(0, "当期已结清"),
    /**
     * 当期已逾期
     */
    OVERDUE(300701, "当期已逾期"),
    /**
     * 当期待还款
     */
    LENDING(300702, "当期待还款"),
    /**
     * 当期部分还款
     */
    PART_REPAY(300704, "当期部分还款"),
    /**
     * 逾期后还款
     */
    OVERDUE_REPAY(300705, "逾期后还款"),
    /**
     * 当期还款中
     */
    REPAYING(300706, "当期还款中");
    private final Integer code;
    private final String msg;
}
