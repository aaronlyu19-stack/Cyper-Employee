package cn.caijiajia.repayengine.service.impl.repay.repaytool.bo;

import cn.caijiajia.repayengine.domain.bo.repaytool.IPayTool;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AoOfflinPay extends PayToolBase implements IPayTool {

    private String aoOfflinPayAccountNo;

    @Override
    public String getPayToolNo() {
        return aoOfflinPayAccountNo;
    }

    @Override
    public IPayTool split(Integer amount) {
        AoOfflinPay aoOfflinPay = new AoOfflinPay();
        aoOfflinPay.setPayType(getPayType());
        aoOfflinPay.setAoOfflinPayAccountNo(aoOfflinPayAccountNo);
        aoOfflinPay.setPayAmount(amount);
        subtract(amount);
        return aoOfflinPay;
    }
}

