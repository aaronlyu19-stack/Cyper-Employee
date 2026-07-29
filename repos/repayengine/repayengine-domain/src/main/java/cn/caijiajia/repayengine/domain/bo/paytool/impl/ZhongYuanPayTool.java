package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/04/06 17:13
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class ZhongYuanPayTool extends PayToolItem {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        ZhongYuanPayTool zhongYuanPay = new ZhongYuanPayTool();
        zhongYuanPay.setPayType(PayType.ZHONGYUAN_PAY);
        zhongYuanPay.setBizSerial(this.bizSerial);
        zhongYuanPay.setLimitedAmount(amount);
        zhongYuanPay.setPayableAmount(amount);
        zhongYuanPay.setPayedAmount(0);
        return zhongYuanPay;
    }

}
