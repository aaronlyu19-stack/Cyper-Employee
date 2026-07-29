package cn.caijiajia.hbloandeal.bo;


/**
 * 还享花交易成功页面信息项
 */
public enum EnjoyPaySuccessTradeItemEnum {

    TRADE_AMOUNT("订单金额"),

    COUPON_AMOUNT("立减金额"),

    MERCHANT_NAME("商户名称"),

    TRADE_TIME("订单时间"),

    TRADE_SEQ_NO("交易流水号"),

    VOUCHER_NUM("付款凭证号");

    private String description;

    EnjoyPaySuccessTradeItemEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
