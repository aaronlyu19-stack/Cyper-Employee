package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author wangzhenbin
 */

public enum CouponTypeEnum {
    //无
    NONE(0),
    INTEREST_FREE(1),   //免息券
    INTEREST(2),        //抵用券（只免第一期）
    INTEREST_OFF(3),     //直减券（可免多期）
    FIXED_FEE_RATE_COUPON(4),  //利息折扣券
    LEND_CASH_REWARD(5),      //返现红包
    FIXED_RATE_COUPON(6),  //利率折扣券
    INTEREST_DISCOUNT_COUPON(7), //利息减免券
    INTEREST_DISCOUNT(8),
    INTEREST_RATE_DISCOUNT(9),
    //免息券（新）
    INTEREST_FREE_NEW(10),
    YHQ_INTEREST(11),
    YHQ_FEERATE(12);

    private int value;

    CouponTypeEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
