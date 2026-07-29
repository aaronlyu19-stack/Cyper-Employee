package cn.caijiajia.paymentengine.common.enums;

/**
 * @author wuxiaoxing
 * @create 2019-01-31 13:41
 */
public enum PayBizTypeCode {
    /**
     * 积分支付
     */
    POINT,
    /**
     * 余额支付
     */
    ACCOUNT,
    /**
     * 普通打款
     */
    MERCH_PAY,
    USER_PAY,
    WECHAT,
    WECHAT_REFUND,
    ALIPAY,
    ALI_REFUND,
    /**
     * 余额提现
     */
    BALANCE_WITHDRAW,
    BALANCE,
    /**
     * 对公打款
     */
    CORPORATE_PAY;

    public static boolean isMerchPay(String value) {
        return MERCH_PAY.equals(PayBizTypeCode.valueOf(value));
    }

    public static boolean isMerchPay(PayBizTypeCode value) {
        return MERCH_PAY.equals(value);
    }

    public static boolean isBalance(String value) {
        return BALANCE.equals(PayBizTypeCode.valueOf(value));
    }

    public static boolean isBalance(PayBizTypeCode value) {
        return BALANCE.equals(value);
    }
}
