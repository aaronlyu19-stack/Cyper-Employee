package cn.caijiajia.payment.form;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author gogogo
 *
 */
public class CardInfoRequestForm {

	@NotBlank
	@Length(min = 10, max = 19)
	private String cardNo;

	@NotNull
	private CardTypeEnum cardType;

	private Boolean validateLength;

	private Boolean validateSuperNet;

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public CardTypeEnum getCardType() {
		return cardType;
	}

	public void setCardType(CardTypeEnum cardType) {
		this.cardType = cardType;
	}

	public Boolean getValidateLength() {
		return validateLength == null ? true : validateLength;
	}

	public void setValidateLength(Boolean validateLength) {
		this.validateLength = validateLength;
	}

	public Boolean getValidateSuperNet() {
		return validateSuperNet;
	}

	public void setValidateSuperNet(Boolean validateSuperNet) {
		this.validateSuperNet = validateSuperNet;
	}
}
