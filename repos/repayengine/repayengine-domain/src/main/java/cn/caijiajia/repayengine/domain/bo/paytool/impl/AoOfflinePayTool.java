package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class AoOfflinePayTool extends PayToolItem {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        AoOfflinePayTool aoOfflinePayTool = new AoOfflinePayTool();
        aoOfflinePayTool.setPayType(PayType.AO_OFFLINE_PAY);
        aoOfflinePayTool.setBizSerial(this.bizSerial);
        aoOfflinePayTool.setLimitedAmount(amount);
        aoOfflinePayTool.setPayableAmount(amount);
        aoOfflinePayTool.setPayedAmount(0);
        return aoOfflinePayTool;
    }
}
