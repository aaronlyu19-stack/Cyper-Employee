package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class BGWOfflinePayTool extends PayToolItem {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        BGWOfflinePayTool bgwOfflinePayTool = new BGWOfflinePayTool();
        bgwOfflinePayTool.setPayType(PayType.BGW_OFFLINE_PAY);
        bgwOfflinePayTool.setPayInstrumentNo(this.getPayInstrumentNo());
        bgwOfflinePayTool.setLimitedAmount(amount);
        bgwOfflinePayTool.setPayableAmount(amount);
        bgwOfflinePayTool.setPayedAmount(0);
        return bgwOfflinePayTool;
    }
}
