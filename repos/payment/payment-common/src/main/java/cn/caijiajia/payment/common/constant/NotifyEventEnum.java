package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 通知事件
 */
@Getter
public enum NotifyEventEnum {

    MERCH_PAY_INTERCEPT_DINGDING("payment.exchange.merchPay.intercept.notify", "payment.trigger.merchPay.intercept.notify", "代付拦截通知"),
    ;

    /**
     * exchange
     */
    private String exchange;

    /**
     * trigger
     */
    private String trigger;

    private String desc;

    NotifyEventEnum(String exchange, String trigger, String desc) {
        this.exchange = exchange;
        this.trigger = trigger;
        this.desc = desc;
    }
}
