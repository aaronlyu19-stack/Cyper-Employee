package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
public enum CreditCardPayChannel {

    /**
     * 平安壹钱包
     */
    PAF_PAY("平安付"),

    ALLINPAY("通联代扣"),

    ALLINCONTRACTPAY("通联协议支付"),

    ALLIN_CHINAPAY("通联银联"),
    ;

    @Getter
    private String caption;

    CreditCardPayChannel(String caption) {
        this.caption = caption;
    }

}
