package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 借款扩展字段枚举
 *
 * @author 付晓飞
 * @date 2025/6/7 16:22
 */
@Getter
public enum LendExtFieldEnum {

    /**
     * 权益相关
     */
    CAN_USE_EQUITY("canUseEquity", "权益是否可用"),
    USED_EQUITY("usedEquity", "是否使用权益"),
    EXPOSE_EQUITY_PRODUCT_CLASS("exposeEquityProductClass", "曝光的权益类型"),
    EXPOSE_EQUITY_TOKEN("exposeEquityToken", "曝光的权益令牌"),
    EQUITY_HOLD_START("equityHoldStart", "权益hold开始时间"),
    EQUITY_HOLD_END("equityHoldEnd", "权益hold结束时间"),
    EQUITY_HOLD_START_CALL("equityHoldStartCall", "权益hold开始时间召回"),
    EQUITY_HOLD_END_CALL("equityHoldEndCall", "权益hold结束时间召回"),
    PUSH_HOLD_START("pushHoldStart", "pushHold开始时间"),
    PUSH_HOLD_END("pushHoldEnd", "pushHold结束时间"),
    PUSH_HOLD_REASON("pushHoldReason", "pushHold原因"),
    HOLD_TYPE("holdType", "hold类型"),
    RISK_PRICING("riskPricing", "风险定价"),

    LEND_LOCATION_LABEL("lendLocationLabel", "借款所在地");

    /**
     * 字段key
     */
    private final String key;
    /**
     * 含义描述
     */
    private final String desc;

    LendExtFieldEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }

}
