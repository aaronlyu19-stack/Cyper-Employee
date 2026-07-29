package cn.caijiajia.channelcore.difference.fql.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/3/24 15:37
 */
@Getter
@AllArgsConstructor
public enum RepaySubStateEnum {

    /**
     * repay_state=1
     */
    LENDING(11, "未还款"),

    LENDING_PART_REPAY(12, "正常部分还款"),
    /**
     * repay_state=10
     */
    EXCEED(101,"逾期"),

    EXCEED_PART_REPAY(102,"逾期部分还款"),

    /**
     * repay_state=20
     */
    EARLY_PAY_OFF(201, "提前结清"),

    PAY_OFF(202, "正常结清"),

    EXCEED_PAY_OFF(203, "逾期结清"),

    ;
    private final Integer code;
    private final String msg;
}
