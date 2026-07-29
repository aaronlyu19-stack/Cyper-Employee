package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum BizDecisionDoLendElementEnum implements IElementProvided {

    /**
     * input
     */
    LEND_AMOUNT("decision_lend_amount", "借款金额"),
    BANK("decision_req_bank", "资方"),
    ASSET_ID("decision_req_assetId", "资金包"),
    ORDER_NO("orderNo,order_no", "订单号"),
    ACTUAL_ANNUAL_FEE_RATE("decision_req_actualAnnualFeeRate", "券后年化利率"),
    STAGE("r_pricing_r_StageAnnualRate,stage", "用户实际借款的分期数"),
    REPAY_CARD_NO("repayCardNo", "还款卡号"),
    UID("uid", "uid"),
    LEND_SOURCE("lendSource", "借款来源"),
    REPAY_CARD_NO_SIGN_CHANNELS("repayCardNoSignChannels", "用户借款申请时还款卡签约支付通道集合"),
    PRODUCT_CD("productCd", "productCd"),
    CARD_BANK("cardBank", "cardBank"),
    LEND_AUDIT_EXTEND_INFO("lendAuditExtendInfo", "贷中风控审核的扩展信息"),
    APPLY_PRINCIPLE("apply_principle", "申请金额"),
    BIZ_TYPE_TAG("bizTypeTagCodeSet", "业务标签"),
    PRINCIPLE("principle", "放款金额"),
    HIT_EQUITY_FLAG("hitEquityFlag", "用户命中权益客群标识"),
    HAS_USED_EQUITY("hasUsedEquity", "用户是否使用权益"),
    CAN_USE_EQUITY("canUseEquity", "用户是否支持权益"),
    EXPOSE_EQUITY_PRODUCT_CLASS("exposeEquityProductClass", "曝光的权益类型"),
    ASSET_SUPPORT_BENEFITS("supportBenefits", "资方是否支持权益放款"),
    RISK_PRICING("riskPricing", "用户风险定价"),

    BUSINESS_TYPE("businessType", "业务类型"),
    LEND_TYPE("lendType", "借款类型"),
    LEND_ROUTE_WAY("lendRouteWay", "是否轮询（POLL轮询、OUT_ST试算）"),

    /**
     * output
     */
    OUTPUT("OUTPUT", "输出"),
    DOCKING_DO_LEND("decisionResult", "是否可以资方放款"),
    OUT_ASSET_ID("assetid", "资方id"),
    OUT_ASSET_BANK("assetbank", "资方bank"),

    // 权益通知结果
    DECISION_RESULT_EQUITY_HOLD("Equityhold", "权益hold"),
    DECISION_RESULT_HOLD_END_TIME("holdend", "hold结束时间"),

    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BizDecisionDoLendElementEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
