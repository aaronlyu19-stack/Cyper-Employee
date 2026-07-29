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
public class CreditCardPay extends PayToolBase implements IPayTool {

    private String cardNo;

    /**
     * 发卡行
     */
    private String bankName;

    @Override
    public String getPayToolNo() {
        return cardNo;
    }

    @Override
    public IPayTool split(Integer amount) {
        CreditCardPay cardPay = new CreditCardPay();
        cardPay.setPayType(getPayType());
        cardPay.setCardNo(cardNo);
        cardPay.setPayAmount(amount);
        subtract(amount);
        return cardPay;
    }
}
