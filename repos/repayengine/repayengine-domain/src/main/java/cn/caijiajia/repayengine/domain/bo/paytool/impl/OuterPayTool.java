package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.paytool.IPayTool;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc：TODO
 * @date：2019-08-21 12:25
 * @author：lujie
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class OuterPayTool extends PayToolItem implements IPayTool {

    //扣款流水号
    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        CouponPayTool couponPay = new CouponPayTool();
        couponPay.setPayType(PayType.COUPON_PAY);
        couponPay.setCouponId(this.bizSerial);
        couponPay.setLimitedAmount(amount);
        couponPay.setPayableAmount(amount);
        couponPay.setPayedAmount(0);
        return couponPay;
    }
}
