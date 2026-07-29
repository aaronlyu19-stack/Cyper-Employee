package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author wuxiaoxing
 * @date 2023/7/31 18:29
 */
@Getter
@AllArgsConstructor
public enum DxmRepaymentType {

    EARLY_PAY_OFF(1,"提前结清还款"),
    EARLY_PAY_PART(2,"提前部分还款"),
    EARLY_PAY_CURRENT(3,"提前还当期"),
    PAY_CURRENT(4,"还款日还当期（正常还款）"),
    OVERDUE_PAY_PART(5,"逾期部分还款"),
    OVERDUE_PAY(6,"逾期结清（结清逾期金额）"),
    OVERDUE_PAY_FIRST(7,"逾期还首逾"),
    ;
    private final Integer code;
    private final String msg;

    public static DxmRepaymentType valueFromCode(Integer code) {
        return Arrays.stream(DxmRepaymentType.values())
                .filter(repaymentType -> repaymentType.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
