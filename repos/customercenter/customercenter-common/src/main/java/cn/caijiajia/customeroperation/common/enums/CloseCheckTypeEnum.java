package cn.caijiajia.customeroperation.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：客户注销校验类型
 *
 * @author 刘豪
 * @date 2024/5/24 10:46
 */

@AllArgsConstructor
@Getter
public enum CloseCheckTypeEnum {
    /**
     * 客户注销校验类型
     */
    VIP("会员资格检查"),

    OVER_PAYMENT("溢缴款检查"),

    LATTE("拿铁资产持仓检查"),

    SOLD("资产出让检查"),

    PRE_LOAN("预借款订单检查"),

    REFUND("退款订单检查"),

    LOAN("借款订单检查"),

    COLLECTION("法诉催收检查"),

    ;


    private final String desc;
}
