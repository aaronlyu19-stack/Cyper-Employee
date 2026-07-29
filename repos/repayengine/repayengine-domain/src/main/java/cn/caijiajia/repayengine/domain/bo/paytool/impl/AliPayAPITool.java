package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/09/24 15:04
 */

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class AliPayAPITool extends PayToolItem {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        AliPayAPITool aliPayAPITool = new AliPayAPITool();
        aliPayAPITool.setPayType(PayType.ALIPAY_API);
        aliPayAPITool.setBizSerial(this.bizSerial);
        aliPayAPITool.setLimitedAmount(amount);
        aliPayAPITool.setPayableAmount(amount);
        aliPayAPITool.setPayedAmount(0);
        return aliPayAPITool;
    }
}
