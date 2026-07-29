package cn.sunline.feignclient.model.yer;

import java.io.Serializable;
import java.util.Date;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.PayAccountType;
import cn.sunline.yer.dictionary.enums.TransType;

/**
 * 支付请求
 */
public class PayReqFeign extends ReqInfo implements Serializable, Cloneable {

	private static final long serialVersionUID = 5415843535427705783L;

	/**
	 * 支付机构
	 */
	@JsonProperty
	@NotBlank(message = "支付机构不能为空")
	protected String payOrg;
	/**
	 * 外部系统
	 */
	@JsonProperty
	@NotBlank
	protected String exSystem;
	/**
	 * 订单号
	 */
	@JsonProperty
	@NotBlank(message = "订单号不能为空")
	protected String orderId;
	/**
	 * 业务日期
	 */
	@JsonProperty
	protected Date transDate;
	/**
	 * 交易金额
	 */
	@JsonProperty
	@NotNull(message = "交易金额不能为空")
	@DecimalMin(value = "0", inclusive = false, message = "交易金额必须大于0")
	@Digits(integer = 15, fraction = 2)
	protected Integer transAmt;
	/**
	 * 交易类型
	 */
	@JsonProperty
	@NotNull(message = "交易类型不能为空")
	protected TransType transType;

	/**
	 * 对公对私标识
	 */
	@JsonProperty
	@NotBlank(
			message = "对公对私标识不能为空"
	)
	protected PayAccountType payAccountType;

	/**
	 * 收款账号，还款时可能使用
	 */
	@JsonProperty
	protected String receiveAccount;

	/**
	 * 银行代码
	 */
	@JsonProperty
	@NotBlank(message="银行代码不能为空")
	protected String bankCode;
	/**
	 * 卡号
	 */
	@JsonProperty
	@NotBlank(message="卡号不能为空")
	protected String cardNo;
	/**
	 * 姓名
	 */
	@JsonProperty
	protected String cardName;
	/**
	 * 手机号
	 */
	@JsonProperty
	protected String mobile;
	/**
	 * 身份证
	 */
	@JsonProperty
	// @NotBlank(message="身份证不能为空")
	protected String idNo;
	/**
	 * 证件类型
	 */
	@JsonProperty
	protected String idType;
	/**
	 * 产品代码
	 */
	@JsonProperty
	protected String productCd;
	/**
	 * 合同号
	 */
	@JsonProperty
	protected String contrNo;
	/**
	 * 借据号
	 */
	@JsonProperty
	protected String billNo;

	/**
	 * 资金方编号
	 */
	@JsonProperty
	protected String fundsNo;
	/**
	 * 是否拆分
	 */
	@JsonProperty
	protected Indicator isSplit;

	public String getPayOrg() {
		return payOrg;
	}

	public void setPayOrg(String payOrg) {
		this.payOrg = payOrg;
	}

	public String getExSystem() {
		return exSystem;
	}

	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Date getTransDate() {
		return transDate;
	}

	public void setTransDate(Date transDate) {
		this.transDate = transDate;
	}

	public Integer getTransAmt() {
		return transAmt;
	}

	public void setTransAmt(Integer transAmt) {
		this.transAmt = transAmt;
	}

	public TransType getTransType() {
		return transType;
	}

	public void setTransType(TransType transType) {
		this.transType = transType;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getCardName() {
		return cardName;
	}

	public void setCardName(String cardName) {
		this.cardName = cardName;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getIdNo() {
		return idNo;
	}

	public void setIdNo(String idNo) {
		this.idNo = idNo;
	}

	public String getIdType() {
		return idType;
	}

	public void setIdType(String idType) {
		this.idType = idType;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public Indicator getIsSplit() {
		return isSplit;
	}

	public void setIsSplit(Indicator isSplit) {
		this.isSplit = isSplit;
	}

	public String getFundsNo() {
		return fundsNo;
	}

	public void setFundsNo(String fundsNo) {
		this.fundsNo = fundsNo;
	}

	public PayAccountType getPayAccountType() {
		return payAccountType;
	}

	public void setPayAccountType(PayAccountType payAccountType) {
		this.payAccountType = payAccountType;
	}

	public String getReceiveAccount() {
		return receiveAccount;
	}

	public void setReceiveAccount(String receiveAccount) {
		this.receiveAccount = receiveAccount;
	}

	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}

	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
}
