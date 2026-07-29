/**
 *
 */
package cn.caijiajia.payment.domain.bo.common.card;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author gogogo
 */
public class GetBankNameForm {
    @NotBlank
    @Length(min = 10, max = 19)
    private String cardBin;

    @NotNull
    private CardTypeEnum cardType;

    public String getCardBin() {
        return cardBin;
    }

    public void setCardBin(String cardBin) {
        this.cardBin = cardBin;
    }

    public CardTypeEnum getCardType() {
        return cardType;
    }

    public void setCardType(CardTypeEnum cardType) {
        this.cardType = cardType;
    }

}
