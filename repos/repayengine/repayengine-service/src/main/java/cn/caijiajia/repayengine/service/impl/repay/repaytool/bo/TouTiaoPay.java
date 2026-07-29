package cn.caijiajia.repayengine.service.impl.repay.repaytool.bo;

import cn.caijiajia.repayengine.domain.bo.repaytool.IPayTool;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author lujie
 * @date 2018/11/29
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TouTiaoPay extends PayToolBase implements IPayTool {

    private String toutiaoPaySeq;

    @Override
    public String getPayToolNo() {
        return toutiaoPaySeq;
    }

    @Override
    public IPayTool split(Integer amount) {
        TouTiaoPay outerPay = new TouTiaoPay();
        outerPay.setPayType(getPayType());
        outerPay.setToutiaoPaySeq(toutiaoPaySeq);
        outerPay.setPayAmount(amount);
        subtract(amount);
        return outerPay;
    }
}
