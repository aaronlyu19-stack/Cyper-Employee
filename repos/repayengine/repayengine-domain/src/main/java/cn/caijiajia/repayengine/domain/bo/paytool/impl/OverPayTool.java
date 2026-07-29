package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.paytool.IPayTool;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class OverPayTool extends PayToolItem implements IPayTool {

    private String overPayAccountNo;

    @Override
    public String getPayToolNo() {
        return overPayAccountNo;
    }


    @Override
    public PayToolItem buildPayTool(Integer amount) {
        OverPayTool overPay = new OverPayTool();
        overPay.setPayType(PayType.OVER_PAY);
        overPay.setOverPayAccountNo(overPayAccountNo);
        overPay.setLimitedAmount(amount);
        overPay.setPayableAmount(amount);
        overPay.setPayedAmount(0);
        return overPay;
    }
}
