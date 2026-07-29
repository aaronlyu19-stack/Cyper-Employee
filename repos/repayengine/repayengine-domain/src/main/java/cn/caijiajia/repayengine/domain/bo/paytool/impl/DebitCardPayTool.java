package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class DebitCardPayTool extends PayToolItem {

    private String cardNo;

    @Override
    public String getPayToolNo() {
        return cardNo;
    }

    @Override
    public PayToolItem buildPayTool(Integer amount) {
        DebitCardPayTool cardPay = new DebitCardPayTool();
        cardPay.setPayType(PayType.DEBIT_CARD);
        cardPay.setCardNo(cardNo);
        cardPay.setPayNo(cardNo);
        cardPay.setLimitedAmount(amount);
        cardPay.setPayableAmount(amount);
        cardPay.setPayedAmount(0);
        return cardPay;
    }
}
