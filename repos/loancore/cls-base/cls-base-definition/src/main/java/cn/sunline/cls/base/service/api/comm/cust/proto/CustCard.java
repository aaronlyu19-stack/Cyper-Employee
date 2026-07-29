package cn.sunline.cls.base.service.api.comm.cust.proto;

import java.io.Serializable;
import java.util.Date;

import javax.validation.constraints.NotNull;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.PayDirection;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.CardType;


/**
 * 客户银行卡</p>
 *  被引用服务列表:</br>
 *  {TFDSetupWithdrawReq}</br>
 * 
 * @author liruilin
 */
public class CustCard implements Serializable {
	private static final long serialVersionUID = -1160054891518445603L;

	@NotNull(message="支付机构代码[payOrgCd]不能为空")
	@Length(max = 20, message = "支付机构代码[payOrgCd]长度不能超过20位")
	@JsonProperty
	private String payOrgCd;

	@NotNull(message="银行卡类型[cardType]不能为空")
	@JsonProperty
	private CardType cardType;
	
	@JsonProperty
	private PayDirection payDirection;

	@NotNull(message="银行代码[bankCode]不能为空")
	@Length(max = 9, message = "银行代码[bankCode]长度不能超过9位")
	@JsonProperty
	private String bankCode;
	
	@NotNull(message="银行名称[bankName]不能为空")
	@Length(max = 40, message = "银行名称[bankName]长度不能超过40位")
	@JsonProperty
	private String bankName;
	
	@NotNull(message="银行卡号[cardNo]不能为空")
	@Length(max = 19, message = "银行卡号[cardNo]长度不能超过19位")
	@JsonProperty
	private String cardNo;
	
	@Length(max = 11, message = "手机号[mobile]长度不能超过11位")
	@JsonProperty
	private String mobile;

	@NotNull(message="绑卡标识[isBind]不能为空")
	@JsonProperty
	private Indicator isBind;


	@JsonProperty
	private Date bindDate;

	public String getPayOrgCd() {
		return payOrgCd;
	}

	public void setPayOrgCd(String payOrgCd) {
		this.payOrgCd = payOrgCd;
	}

	public CardType getCardType() {
		return cardType;
	}

	public void setCardType(CardType cardType) {
		this.cardType = cardType;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public Indicator getIsBind() {
		return isBind;
	}

	public void setIsBind(Indicator isBind) {
		this.isBind = isBind;
	}

	public Date getBindDate() {
		return bindDate;
	}

	public void setBindDate(Date bindDate) {
		this.bindDate = bindDate;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	
	public PayDirection getPayDirection() {
		return payDirection;
	}
	
	public void setPayDirection(PayDirection payDirection) {
		this.payDirection = payDirection;
	}
	
	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
