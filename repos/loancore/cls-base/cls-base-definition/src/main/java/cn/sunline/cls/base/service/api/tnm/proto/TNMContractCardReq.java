package cn.sunline.cls.base.service.api.tnm.proto;

import org.hibernate.validator.constraints.Length;
import javax.validation.constraints.NotBlank;

import cn.sunline.cls.param.enums.PayDirection;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.CardType;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 合同银行卡维护 请求体
 * @author chenpengyu 13526652680
 * 2017年3月28日 下午4:42:45
 */
public class TNMContractCardReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号, 复用不做非空校验
	 */
	@Length(max = 32, message = "客户编号[custId]长度不能超过32位")
	@JsonProperty
	private String custId;
	
	/**
	 * 合同号, 复用不做非空校验
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 银行代码
	 */
	@NotBlank(message="银行代码[bankCode]不能为空")
	@JsonProperty
	private String bankCode;
	
	/**
	 * 银行名称
	 */
	@NotBlank(message="银行名称[bankName]不能为空")
	@JsonProperty
	private String bankName;
	
	/**
	 * 银行卡号
	 */
	@NotBlank(message="银行卡号[cardNo]不能为空")
	@JsonProperty
	private String cardNo;
	
	/**
	 * 银行卡类型
	 */
	@JsonProperty
	private CardType cardType;
	
	/**
	 * 银行卡代收付类型
	 */
	@JsonProperty
	private PayDirection payDirection;
	
	/**
	 * 手机号
	 */
	@Length(max = 11, message = "手机号[mobile]长度不能超过11位")
	@JsonProperty
	private String mobile;
	
	
	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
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

}
