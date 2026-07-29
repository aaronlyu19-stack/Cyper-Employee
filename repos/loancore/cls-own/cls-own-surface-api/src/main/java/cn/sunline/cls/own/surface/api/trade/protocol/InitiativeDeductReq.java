/**
 * Project Name:cls-surface-api <br/>
 * File Name:DeductReq.java <br/>
 * Package Name:cn.sunline.cls.own.surface.api.trade.protocol <br/>
 * Date:2017年4月14日下午3:47:32 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved.
 * 
 */
package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;

/**
 * <p>
 * 主动划扣请求对象
 * </p>
 * 
 * @version 1.0 2017年4月14日 Zcoup 修改内容:初版
 */

public class InitiativeDeductReq implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 合同号
	 */
	private String contrNo;

	/**
	 * 客户姓名
	 */
	private String custName;

	/**
	 * 客户ID
	 */
	private String custId;

	/**
	 * 证件号码
	 */
	private String certNo;

	/**
	 * 手机号
	 */
	private String phone;

	/**
	 * 借据号
	 */
	private String billNo;

	/**
	 * 银行名称
	 */
	private String bankName;

	/**
	 * 扣款卡号
	 */
	private String cardNo;

	/**
	 * 划扣金额
	 */
	private String txnAmt;

	/**
	 * 减免类型
	 */
	private String reduceType;

	/**
	 * 减免罚息
	 */
	private String reducePenalty;

	/**
	 * 减免滞纳金
	 */
	private String reduceLateFee;

	/**
	 * 减免罚金
	 */
	private String reduceMulct;

	/**
	 * 判断服务调用标识
	 */
	private String flag;

	public String getFlag() {
		return flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCertNo() {
		return certNo;
	}

	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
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

	public String getTxnAmt() {
		return txnAmt;
	}

	public void setTxnAmt(String txnAmt) {
		this.txnAmt = txnAmt;
	}

	public String getReduceType() {
		return reduceType;
	}

	public void setReduceType(String reduceType) {
		this.reduceType = reduceType;
	}

	public String getReducePenalty() {
		return reducePenalty;
	}

	public void setReducePenalty(String reducePenalty) {
		this.reducePenalty = reducePenalty;
	}

	public String getReduceLateFee() {
		return reduceLateFee;
	}

	public void setReduceLateFee(String reduceLateFee) {
		this.reduceLateFee = reduceLateFee;
	}

	public String getReduceMulct() {
		return reduceMulct;
	}

	public void setReduceMulct(String reduceMulct) {
		this.reduceMulct = reduceMulct;
	}

}
