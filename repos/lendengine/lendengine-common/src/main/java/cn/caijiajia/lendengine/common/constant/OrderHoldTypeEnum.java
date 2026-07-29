package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * 订单hold场景枚举
 *
 * @author 付晓飞
 * @date 2025/7/16 15:35
 */
@Getter
public enum OrderHoldTypeEnum {

    /**
     * 权益倒计时hold
     */
    EQUITY_COUNT_DOWN_HOLD("equityHold", "权益倒计时hold"),
    /**
     * 权益hold(召回)
     */
    EQUITY_HOLD("equityHoldCall", "权益hold(召回)"),
    /**
     * 推单hold
     */
    PUSH_HOLD("pushHold", "推单hold"),
    ;

    OrderHoldTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 枚举code
     */
    private final String code;

    /**
     * 描述
     */
    private final String desc;

}
