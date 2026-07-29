package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DeductWayEnum {



    THIRD_PAY_DEDUCT(Boolean.TRUE, "第三方支付扣款"),

    PARTNER_DEDUCT(Boolean.FALSE, "合作伙伴扣款"),
    XD_DEDUCT(Boolean.TRUE, "小贷"),
    OFFLINE_PAY(Boolean.FALSE, "线下还款"),

    ;

    /**
     * 线上，线下标记
     * true：线上
     * false：线下
     */
    private Boolean online;

    /**
     * 描述
     */
    private String desc;
}
