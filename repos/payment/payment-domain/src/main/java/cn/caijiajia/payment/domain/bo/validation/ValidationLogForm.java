package cn.caijiajia.payment.domain.bo.validation;


import javax.validation.constraints.NotBlank;

/**
 * Created by lijunyang on 16/11/21.
 */
public class ValidationLogForm {
    @NotBlank
    private String uid;
    @NotBlank
    private String cardNo;
    @NotBlank
    private String cardType;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }
}
