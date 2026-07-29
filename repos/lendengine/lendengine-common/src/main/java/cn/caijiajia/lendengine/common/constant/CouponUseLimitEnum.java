package cn.caijiajia.lendengine.common.constant;

/**
 * 优惠券使用条件限制筛选项
 *
 * @author 黄昊
 * @date 2024/6/18 4:34 PM
 */
public enum CouponUseLimitEnum {
    //交易金额
    TRADE_AMOUNT("交易金额", "tradeAmountFilterServiceImpl"),
    TRADE_STAGE("交易期数", "tradeStageFilterServiceImpl"),
    TRADE_TYPE("交易类型", "tradeTypeFilterServiceImpl"),
    DCP_ACCOUNT_TYPES("二类户类型", "dcpAccountTypesFilterServiceImpl"),
    PAY_CHANNELS("支付渠道", "payChannelsFilterServiceImpl"),
    SUPPORT_CHANNELS("支付渠道", "supportChannelsFilterServiceImpl"),
    //    MALL_PAY_RANGE("商城使用范围","mallPayRangeFilterServiceImpl"),
    GOODS_IDS("商品id", "goodsIdsFilterServiceImpl"),
    DISCOUNT_RATIO_LIMIT_VALUE("利率下限", "discountRatioLimitValueFilterServiceImpl"),
    PAGE_IDS("页面id", "pageIdsFilterServiceImpl"),
    LEND_AMOUNT("借款金额", "lendAmountFilterServiceImpl"),
    LEND_STAGE("借款期数", "lendStageFilterServiceImpl"),
    APPLY_TO_BIZ_TYPES("可使用业务类型", "applyToBizTypesFilterServiceImpl"),
    SPECIFIC_COUPON_TYPES("需要计算年化利率的券", "specialCouponTypesFilterServiceImpl"),
    FULL_MINUS_OR_FIRST_LOAN("满额或首次借款", "fullMinusOrFirstLoanFilterServiceImpl"),
    TRADE_FULL_MINUS_STAGE_AMOUNT("交易满减券分期金额限制", "tradeFullMinusStageAmountImpl"),
    TRADE_FULL_MINUS_TRANS_AMOUNT("交易满减券交易金额限制", "tradeFullMinusTransAmountImpl"),
    ASSET_BANK_COUPON_SUPPORT("资方银行是否支持", "assetBankCouponSupportImpl");


    private String desc;

    private String filterServiceBeanName;

    CouponUseLimitEnum(String desc, String filterServiceBeanName) {

        this.desc = desc;

        this.filterServiceBeanName = filterServiceBeanName;
    }

    public String getDesc() {
        return desc;
    }

    public String getFilterServiceBeanName() {
        return filterServiceBeanName;
    }

}
