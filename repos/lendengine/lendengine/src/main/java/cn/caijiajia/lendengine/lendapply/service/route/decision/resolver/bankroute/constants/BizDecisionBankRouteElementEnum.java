package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum BizDecisionBankRouteElementEnum implements IElementProvided {

    /**
     * input
     */
    CHANNEL("channel", "渠道"),
    PRODUCT_CD("productCd", "productCd"),
    STAGE("stage", "分期"),
    ORDER_NO("orderNo", "订单号"),
    /**
     * 轮询场景取用户实际借款利率；有参路由取券后利率；营销方案降级后，可能刷新为最新的券后利率
     */
    ACTUAL_ANNUAL_FEE_RATE("decision_req_actual_annual_fee_rate", "真实年化费率"),
    DOCKING_RESULT_REASON("decision_req_docking_result_reason", "资方放款结果原因"),
    DOCKING_RESULT_REASON_LIST("decision_req_docking_result_reason_list", "资方放款结果原因列表"),
    REPAY_CARD_NO_SIGN_CHANNELS("repayCardNoSignChannels", "用户借款申请时还款卡签约支付通道集合"),
    APPLY_PRINCIPAL("apply_principal", "用户借款申请时的金额"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BizDecisionBankRouteElementEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
