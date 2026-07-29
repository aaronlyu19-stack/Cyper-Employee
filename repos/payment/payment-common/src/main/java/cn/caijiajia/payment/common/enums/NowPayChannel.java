package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * Created by roderickWang on 3/6/17.
 */
public enum NowPayChannel {
    CHINA_PAY("11"),
    ALI_PAY("12"),
    WE_CHAT_PAY("13"),
    POINT_PAY("16"),
    VALUE_CARD_PAY("19"),
    BAIDU_PAY("50");

    @Getter
    private String type;

    NowPayChannel(String type) {
        this.type = type;
    }
}
