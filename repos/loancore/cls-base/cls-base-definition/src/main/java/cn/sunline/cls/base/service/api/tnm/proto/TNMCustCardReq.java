package cn.sunline.cls.base.service.api.tnm.proto;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.Length;
import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.CardType;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户银行卡维护 请求体
 * @author chenpengyu 13526652680
 * 2017年3月28日 下午3:13:47
 */
public class TNMCustCardReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@NotNull(message="客户编号[custId]不能为空")
	@Length(max = 32, message = "客户编号[custId]长度不能超过32位")
	@JsonProperty
	private String custId;
	
	/**
	 * 支付机构代码
	 */
	@NotNull(message="支付机构代码[payOrgCd]不能为空")
	@Length(max = 20, message = "支付机构代码[payOrgCd]长度不能超过20位")
	@JsonProperty
	private String payOrgCd;
	
	/**
	 * 银行代码
	 */
	@JsonProperty
	private String bankCode;
	
	/**
	 * 银行名称
	 */
	@JsonProperty
	private String bankName;
	
	/**
	 * 银行卡号
	 */
	@NotBlank(message="银行卡号不能为空")
	@JsonProperty
	private String cardNo;
	
	/**
	 * 银行卡类型
	 */
	@JsonProperty
	private CardType cardType;
	
	/**
	 * 操作类型
	 */
	@NotNull(message="操作类型[opt]不能为空")
	@JsonProperty
	private String opt;
	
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

	public String getOpt() {
		return opt;
	}

	public void setOpt(String opt) {
		this.opt = opt;
	}

}
