package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款方式
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRepaymentType {
    EQUAL_PRINCIPAL("等额本金"),
    EQUAL_PRINCIPAL_AND_INTEREST("等额本息"),
    INTEREST_BEFORE_PRINCIPAL("先息后本"),
    ;

    private String desc;

}
