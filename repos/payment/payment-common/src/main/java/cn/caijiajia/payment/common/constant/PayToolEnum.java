package cn.caijiajia.payment.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付工具
 */
@Getter
@AllArgsConstructor
public enum PayToolEnum {

    DEBIT_CARD("DEBIT_CARD", "银行卡"),
    ALIPAY("ALIPAY", "支付宝"),
    WECHAT("WECHAT", "微信"),
    ;

    private String code;

    private String desc;

}
