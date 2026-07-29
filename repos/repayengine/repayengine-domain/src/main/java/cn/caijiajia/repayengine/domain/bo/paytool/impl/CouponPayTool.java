package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 优惠券方式支付，适用于固定金额支付的券
 *
 * @author lujie
 * @date 2019-09-28
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class CouponPayTool extends PayToolItem {

    private String couponId;

    @Override
    public String getPayToolNo() {
        return couponId;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        CouponPayTool couponPay = new CouponPayTool();
        couponPay.setPayType(PayType.COUPON_PAY);
        couponPay.setCouponId(this.couponId);
        couponPay.setLimitedAmount(amount);
        couponPay.setPayableAmount(amount);
        couponPay.setPayedAmount(0);
        return couponPay;
    }
}
