package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/09/24 15:00
 */

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class AliPaySDKTool extends PayToolItem {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        AliPaySDKTool aliPaySDKTool = new AliPaySDKTool();
        aliPaySDKTool.setPayType(PayType.ALIPAY_SDK);
        aliPaySDKTool.setBizSerial(this.bizSerial);
        aliPaySDKTool.setLimitedAmount(amount);
        aliPaySDKTool.setPayableAmount(amount);
        aliPaySDKTool.setPayedAmount(0);
        return aliPaySDKTool;
    }
}
