package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款方式
 *
 * @author wuxiaoxing
 * @date 2024/7/4 17:49
 */
@Getter
@AllArgsConstructor
public enum HtjrRepayMethod {
    FIXED_INSTALLMENT("等额本息"),
    FIXED_PRINCIPAL("等额本金"),
    FIXED_PRINCIPAL_INSTALLMENT("等本等息"),
    EQUAL_REPAY_AMOUNT("等额还款"),
    INTEREST_FIRST("先息后本"),

    ;
    private String desc;
}
