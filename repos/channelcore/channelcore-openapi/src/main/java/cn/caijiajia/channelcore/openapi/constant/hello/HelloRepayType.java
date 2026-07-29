package cn.caijiajia.channelcore.openapi.constant.hello;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * hello还款类型
 */
@Getter
@AllArgsConstructor
public enum HelloRepayType {
    REPAY_CURRENT("1","当期结清"),
    OVERDUE_REPAY("2","逾期还款"),
    PAY_OFF("3","全部结清");

    private final String code;
    private final String desc;

}
