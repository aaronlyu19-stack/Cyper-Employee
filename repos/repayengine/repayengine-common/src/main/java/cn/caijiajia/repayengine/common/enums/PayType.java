package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum PayType {

    /**
     * 外部渠道扣款,适用于不通过 Payment 或 Docking 渠道扣款的情况，如今日头条API渠道
     */
    TOUTIAO_PAY("头条渠道扣款"),
    /**
     * 系统调账使用，外部调用请勿使用该类型
     */
    SYSTEM_PAY("系统调整兼容"),
    /**
     * 适用于微信支付的情况，微信支付是已扣款后入账
     */
    WECHAT_PAY("微信支付"),
    /**
     * 适用于通过借记卡支付的情况
     */
    DEBIT_CARD("银行卡支付"),
    /**
     * 适用于通过数禾自有账户体系的扣款
     */
    OVER_PAY("溢缴款支付"),
    @Deprecated
    BALANCE_PAY("溢缴款支付"),
    /**
     * 数禾线下还款
     */
    AO_OFFLINE_PAY("AO线下还款"),
    /**
     * 资方线下还款
     */
    BGW_OFFLINE_PAY("资方线下还款"),
    /**
     * 适用于抵用券支付的情况
     */
    COUPON_PAY("抵用券支付"),
    /**
     * 适用于折扣券支付的情况
     */
    DEDUCT_PAY("折扣券支付"),
    /**
     * 适用于中原批扣、线下还款数据回灌
     */
    ZHONGYUAN_PAY("中原支付"),
    /**
     * 适用于美团api还款数据回灌
     */
    MEITUAN_PAY("美团支付"),
    /**
     * 适用于海尔批扣、线下还款数据回灌
     */
    HAIER_PAY("海尔支付"),
    /**
     * 适用于支付宝app支付的情况
     */
    ALIPAY_SDK("支付宝支付"),
    /**
     * 适用于支付宝API（后台支付）支付的情况
     */
    ALIPAY_API("支付宝支付"),

    /**
     * 适用于众安批扣、线下还款数据回灌
     */
    ZA_PAY("众安支付"),

    /**
     * 资方线下支付，SNBANK新增
     */
    FUND_OFFLINE_PAY("资方线下支付"),
    /**
     * 兴业消金回灌支付
     */
    XYXJ_PAY("兴业消金回灌支付"),
    /**
     * XWBANK回灌支付
     */
    XWBANK_PAY("新网银行回灌支付"),
    /**
     * FMFR回灌支付
     */
    FMFR_PAY("富民银行回灌支付"),
    ;

    @Getter
    private String caption;

    PayType(String caption) {
        this.caption = caption;
    }

    public static boolean isWechatPay(String value) {
        return WECHAT_PAY.name().equals(value);
    }

    public static boolean isCard(String value) {
        return DEBIT_CARD.name().equals(value);
    }

    public static boolean isOverPay(String value) {
        return OVER_PAY.name().equals(value) || BALANCE_PAY.name().equals(value);
    }

    public static boolean isSuccessRecharge(String value) {
        return ZHONGYUAN_PAY.name().equals(value) || MEITUAN_PAY.name().equals(value) || HAIER_PAY.name().equals(value)
                || ZA_PAY.name().equals(value) || XYXJ_PAY.name().equals(value) || XWBANK_PAY.name().equals(value) || FMFR_PAY.name().equals(value);
    }
    public static boolean isSuccessRecharge(PayType value) {
        return isSuccessRecharge(value.name());
    }

    public static boolean isCouponPay(String value) {
        return COUPON_PAY.name().equals(value);
    }

    /**
     * 判断支付方式是否线下还款
     * @param value 支付方式
     * @return 是否线下还款
     */
    public static boolean isAoOfflinePay(String value) {
        return AO_OFFLINE_PAY.name().equals(value);
    }

    /**
     * 判断支付方式是否线下还款
     * @param value 支付方式
     * @return 是否线下还款
     */
    public static boolean isAoOfflinePay(PayType value) {
        return AO_OFFLINE_PAY.equals(value);
    }

    public static boolean isDeductPay(String value) {
        return DEDUCT_PAY.name().equals(value);
    }

    public static boolean isWechatPay(PayType value) {
        return isWechatPay(value.name());
    }

    public static boolean isAliPaySDK(PayType value) {
        return isAliPaySDK(value.name());
    }

    private static boolean isAliPaySDK(String value) {
        return ALIPAY_SDK.name().equals(value);
    }

    public static boolean isCard(PayType value) {
        return isCard(value.name());
    }

    public static boolean isOverPay(PayType value) {
        return isOverPay(value.name());
    }

    public static boolean isCouponPay(PayType value) {
        return isCouponPay(value.name());
    }

    public static boolean isDeductPay(PayType value) {
        return isDeductPay(value.name());
    }

    public static boolean isZhongYuanPay(String value) { return ZHONGYUAN_PAY.name().equals(value); }

    public static boolean isZhongYuanPay(PayType value) { return isZhongYuanPay(value.name()); }

    public static boolean isMeiTuanPay(String value) { return MEITUAN_PAY.name().equals(value); }

    public static boolean isMeiTuanPay(PayType value) { return isMeiTuanPay(value.name()); }

    public static boolean isHaierPay(String value) { return HAIER_PAY.name().equals(value); }

    public static boolean isHaierPay(PayType value) { return isHaierPay(value.name()); }
    public static boolean isOnlinePay(PayType value) { return isOnlinePay(value.name()); }

    private static boolean isOnlinePay(String value) {
         return PayType.DEBIT_CARD.name().equals(value) || PayType.ALIPAY_SDK.name().equals(value)
                 ||PayType.ALIPAY_API.name().equals(value) || PayType.WECHAT_PAY.name().equals(value);
    }
}
