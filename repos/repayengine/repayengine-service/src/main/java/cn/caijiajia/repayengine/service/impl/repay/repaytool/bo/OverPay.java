package cn.caijiajia.repayengine.service.impl.repay.repaytool.bo;

import cn.caijiajia.repayengine.domain.bo.repaytool.IPayTool;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OverPay extends PayToolBase implements IPayTool {

    private String overPayAccountNo;

    @Override
    public String getPayToolNo() {
        return overPayAccountNo;
    }

    @Override
    public IPayTool split(Integer amount) {
        OverPay overPay = new OverPay();
        overPay.setPayType(getPayType());
        overPay.setOverPayAccountNo(overPayAccountNo);
        overPay.setPayAmount(amount);
        subtract(amount);
        return overPay;
    }
}
