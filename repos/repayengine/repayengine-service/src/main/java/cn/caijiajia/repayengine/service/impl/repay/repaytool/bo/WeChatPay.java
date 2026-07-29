package cn.caijiajia.repayengine.service.impl.repay.repaytool.bo;

import cn.caijiajia.repayengine.domain.bo.repaytool.IPayTool;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2018/12/4
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WeChatPay extends PayToolBase implements IPayTool {

    private String bizSerial;

    @Override
    public String getPayToolNo() {
        return bizSerial;
    }

    @Override
    public IPayTool split(Integer amount) {
        WeChatPay weChatPay = new WeChatPay();
        weChatPay.setPayType(getPayType());
        weChatPay.setBizSerial(bizSerial);
        weChatPay.setPayAmount(amount);
        subtract(amount);
        return weChatPay;
    }
}
