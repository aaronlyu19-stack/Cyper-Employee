package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/04/13 13:53
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class FundOfflinePayTool extends PayToolItem {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        FundOfflinePayTool fundOfflinePay = new FundOfflinePayTool();
        fundOfflinePay.setPayType(PayType.FUND_OFFLINE_PAY);
        fundOfflinePay.setBizSerial(this.bizSerial);
        fundOfflinePay.setLimitedAmount(amount);
        fundOfflinePay.setPayableAmount(amount);
        fundOfflinePay.setPayedAmount(0);
        return fundOfflinePay;
    }

}
