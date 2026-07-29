package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 * @date 2018/12/4
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class WeChatPayTool extends PayToolItem {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        WeChatPayTool weChatPay = new WeChatPayTool();
        weChatPay.setPayType(PayType.WECHAT_PAY);
        weChatPay.setBizSerial(this.bizSerial);
        weChatPay.setLimitedAmount(amount);
        weChatPay.setPayableAmount(amount);
        weChatPay.setPayedAmount(0);
        return weChatPay;
    }
}
