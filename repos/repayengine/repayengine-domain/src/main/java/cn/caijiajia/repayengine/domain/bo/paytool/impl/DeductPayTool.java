package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 折扣券方式支付，适用于按比例抵扣的券
 *
 * @author lujie
 * @date 2019-09-28
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class DeductPayTool extends PayToolItem {

    /**
     * 券编号
     */
    private String couponId;

    /**
     * 最大抵扣金额，单位分-来自折扣券的 userConditions 取值
     */
    private Integer redeemAmtMaxLimit;
    /**
     * 固定折扣比例，单位%，即取值20表示百分之二十-来自折扣券的 userConditions 取值
     */
    private BigDecimal discountRatioValue;

    @Override
    public String getPayToolNo() {
        return couponId;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        DeductPayTool deductPay = new DeductPayTool();
        deductPay.setPayType(PayType.DEDUCT_PAY);
        deductPay.setCouponId(this.couponId);
        deductPay.setLimitedAmount(amount);
        deductPay.setPayableAmount(amount);
        deductPay.setPayedAmount(0);
        deductPay.setDiscountRatioValue(new BigDecimalBuilder(0).valueof());
        deductPay.setRedeemAmtMaxLimit(0);
        return deductPay;
    }

}
