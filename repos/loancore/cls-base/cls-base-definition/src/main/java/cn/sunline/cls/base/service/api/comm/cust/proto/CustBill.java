package cn.sunline.cls.base.service.api.comm.cust.proto;

import java.math.BigDecimal;
import java.util.Date;

import javax.validation.constraints.Digits;


import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 抵押票据
 * 
 * @author Lisy
 * @date 2017年5月8日
 * @version 1.0 
 */
public class CustBill extends CustMortgage{
	private static final long serialVersionUID = 1L;
	/**
	 *单据类型
	*/
	@JsonProperty
	public String billType;
	/**
	 *买方id
	*/
	@JsonProperty
	public String buyerId;
	/**
	 *买方法人自然人编号
	*/
	@JsonProperty
	public String buyerCustNo;
	/**
	 *买方名称
	*/
	@JsonProperty
	public String buyerName;
	/**
	 *单据账面币种
	*/
	@JsonProperty
	public String billBookCurr;
	/**
	 *单据账面金额
	*/
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	public BigDecimal billBookAmt;
	/**
	 *单据开立日期
	*/
	@JsonProperty
	public Date billOpenDate;
	/**
	 *单据预付款日期
	*/
	@JsonProperty
	public Date billPayDate;
	/**
	 *匹配scis
	*/
	@JsonProperty
	public String matchScis;
	/**
	 *scis付款状态
	*/
	@JsonProperty
	public String paystatusScis;
	/**
	 *scis付款金额
	*/
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	public BigDecimal payamtScis;
	/**
	 *ltv
	*/
	@JsonProperty
	public BigDecimal ltv;
	public String getBillType() {
		return billType;
	}
	public String getBuyerId() {
		return buyerId;
	}
	public String getBuyerCustNo() {
		return buyerCustNo;
	}
	public String getBuyerName() {
		return buyerName;
	}
	public String getBillBookCurr() {
		return billBookCurr;
	}
	public BigDecimal getBillBookAmt() {
		return billBookAmt;
	}
	public Date getBillOpenDate() {
		return billOpenDate;
	}
	public Date getBillPayDate() {
		return billPayDate;
	}
	public String getMatchScis() {
		return matchScis;
	}
	public String getPaystatusScis() {
		return paystatusScis;
	}
	public BigDecimal getPayamtScis() {
		return payamtScis;
	}
	public BigDecimal getLtv() {
		return ltv;
	}
	public void setBillType(String billType) {
		this.billType = billType;
	}
	public void setBuyerId(String buyerId) {
		this.buyerId = buyerId;
	}
	public void setBuyerCustNo(String buyerCustNo) {
		this.buyerCustNo = buyerCustNo;
	}
	public void setBuyerName(String buyerName) {
		this.buyerName = buyerName;
	}
	public void setBillBookCurr(String billBookCurr) {
		this.billBookCurr = billBookCurr;
	}
	public void setBillBookAmt(BigDecimal billBookAmt) {
		this.billBookAmt = billBookAmt;
	}
	public void setBillOpenDate(Date billOpenDate) {
		this.billOpenDate = billOpenDate;
	}
	public void setBillPayDate(Date billPayDate) {
		this.billPayDate = billPayDate;
	}
	public void setMatchScis(String matchScis) {
		this.matchScis = matchScis;
	}
	public void setPaystatusScis(String paystatusScis) {
		this.paystatusScis = paystatusScis;
	}
	public void setPayamtScis(BigDecimal payamtScis) {
		this.payamtScis = payamtScis;
	}
	public void setLtv(BigDecimal ltv) {
		this.ltv = ltv;
	}
	
}
