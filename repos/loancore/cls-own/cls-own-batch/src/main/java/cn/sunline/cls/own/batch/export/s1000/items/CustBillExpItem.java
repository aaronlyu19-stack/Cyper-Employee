package cn.sunline.cls.own.batch.export.s1000.items;

import cn.sunline.common.struct.CChar;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 卸数文件接口 票据
 * @author chenpengyu 13526652680
 * 2017年6月6日 下午2:59:29
 */
public class CustBillExpItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 10)
	public String custId;
	
	/**
	 * 单据类型
	 */
	@CChar(value = 8, order = 20)
	public String billType;
	
	/**
	 * 单据编号
	 */
	@CChar(value = 32, order = 30)
	public String billId;
	
	/**
	 * 抵质押物编号
	 */
	@CChar(value = 32, order = 40)
	public String mortId;
	
	/**
	 * 买方ID
	 */
	@CChar(value = 32, order = 50)
	public String buyerId;
	
	/**
	 * 买方法人自然人编号
	 */
	@CChar(value = 32, order = 60)
	public String buyerCustNo;
	
	/**
	 * 买方名称
	 */
	@CChar(value = 64, order = 70)
	public String buyerName;
	
	/**
	 * 单据账面币种
	 */
	@CChar(value = 32, order = 80)
	public String billBookCurr;
	
	/**
	 * 单据账面金额
	 */
	@CChar(value = 32, order = 90)
	public BigDecimal billBookAmt;
	
	/**
	 * 单据开立日期
	 */
	@CChar(value = 32, order = 100, datePattern = "yyyy-MM-dd")
	public Date billOpenDate;
	
	/**
	 * 单据预付款日期
	 */
	@CChar(value = 32, order = 110, datePattern = "yyyy-MM-dd")
	public Date billPayDate;
	
	/**
	 * 匹配SCIS
	 */
	@CChar(value = 8, order = 120)
	public String matchScis;
	
	/**
	 * SCIS付款状态
	 */
	@CChar(value = 16, order = 130)
	public String paystatusScis;
	
	/**
	 * SCIS付款金额
	 */
	@CChar(value = 32, order = 140)
	public BigDecimal payamtScis;
	
	/**
	 * LTV
	 */
	@CChar(value = 32, order = 150)
	public BigDecimal ltv;
	
	/**
	 * 合同编号
	 */
	@CChar(value = 32, order = 160)
	public String contrNo;
	
	/**
	 * 借据编号
	 */
	@CChar(value = 32, order = 170)
	public String billNo;
	
	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getBillType() {
		return billType;
	}

	public void setBillType(String billType) {
		this.billType = billType;
	}

	public String getBillId() {
		return billId;
	}

	public void setBillId(String billId) {
		this.billId = billId;
	}

	public String getMortId() {
		return mortId;
	}

	public void setMortId(String mortId) {
		this.mortId = mortId;
	}

	public String getBuyerId() {
		return buyerId;
	}

	public void setBuyerId(String buyerId) {
		this.buyerId = buyerId;
	}

	public String getBuyerCustNo() {
		return buyerCustNo;
	}

	public void setBuyerCustNo(String buyerCustNo) {
		this.buyerCustNo = buyerCustNo;
	}

	public String getBuyerName() {
		return buyerName;
	}

	public void setBuyerName(String buyerName) {
		this.buyerName = buyerName;
	}

	public String getBillBookCurr() {
		return billBookCurr;
	}

	public void setBillBookCurr(String billBookCurr) {
		this.billBookCurr = billBookCurr;
	}

	public BigDecimal getBillBookAmt() {
		return billBookAmt;
	}

	public void setBillBookAmt(BigDecimal billBookAmt) {
		this.billBookAmt = billBookAmt;
	}

	public Date getBillOpenDate() {
		return billOpenDate;
	}

	public void setBillOpenDate(Date billOpenDate) {
		this.billOpenDate = billOpenDate;
	}

	public Date getBillPayDate() {
		return billPayDate;
	}

	public void setBillPayDate(Date billPayDate) {
		this.billPayDate = billPayDate;
	}

	public String getMatchScis() {
		return matchScis;
	}

	public void setMatchScis(String matchScis) {
		this.matchScis = matchScis;
	}

	public String getPaystatusScis() {
		return paystatusScis;
	}

	public void setPaystatusScis(String paystatusScis) {
		this.paystatusScis = paystatusScis;
	}

	public BigDecimal getPayamtScis() {
		return payamtScis;
	}

	public void setPayamtScis(BigDecimal payamtScis) {
		this.payamtScis = payamtScis;
	}

	public BigDecimal getLtv() {
		return ltv;
	}

	public void setLtv(BigDecimal ltv) {
		this.ltv = ltv;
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

}
