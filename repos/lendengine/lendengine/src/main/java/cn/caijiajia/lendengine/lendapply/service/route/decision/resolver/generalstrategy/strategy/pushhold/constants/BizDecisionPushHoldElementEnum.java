package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * push hold 策略枚举
 *
 * @author 付晓飞
 * @date 2025/8/25 10:30
 */
public enum BizDecisionPushHoldElementEnum implements IElementProvided {

    /**
     * input
     */
    BANK("decision_req_bank", "资方"),
    ASSET_ID("decision_req_assetId", "资产包"),
    TC_ZYB_BOTTOM("heavyRouteTcZybBottom", "重资产路由头寸zyb兜底"),
    LEND_ROUTE_WAY("lendRouteWay", "路由调用类型"),
    /**
     * output
     */
    PUSH_HOLD("Fundhold", "是否hold账"),
    HOLD_END_TIME("holdend", "hold账结束时间"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BizDecisionPushHoldElementEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
