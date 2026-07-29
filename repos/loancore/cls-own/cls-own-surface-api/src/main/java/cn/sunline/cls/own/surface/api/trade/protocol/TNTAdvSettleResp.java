/**
 * 
 */
package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 提前结清试算响应体
 * 
 * copy by huangzewen
 */
public class TNTAdvSettleResp implements Serializable {

	private static final long serialVersionUID = 1L;
	/*
	 * 结清本金
	 */
	protected BigDecimal principal;
	/*
	 * 结清利息
	 */
	protected BigDecimal interest;
	/*
	 * 结清费用列表
	 */
	protected List<TNTAdvSettleFeeItem> settleFeeList;
	/*
	 * 扣款总额
	 */
	protected BigDecimal totalCutAmt;

	/**
	 * 平台应答码
	 */
	protected String respCode;
	/**
	 * 平台应答信息
	 */
	protected String respDesc;

	/*
	 * 合同号
	 */
	protected String contrNo;
	/*
	 * 交易手续费
	 */
	protected BigDecimal txnFeeAmt;
	/*
	 * 灵活还款包节省手续费
	 */
	protected BigDecimal flexReduceAmt;
	
	/*
	 * 总扣款金额
	 */
	protected BigDecimal repayAmt;
	
	
	/*
	 * 借据号
	 */
	protected String billNo;

	/**
	 * 申请件单号
	 */
	protected String applyNo;

	public BigDecimal getPrincipal() {
		return principal;
	}

	public void setPrincipal(BigDecimal principal) {
		this.principal = principal;
	}

	public BigDecimal getInterest() {
		return interest;
	}

	public void setInterest(BigDecimal interest) {
		this.interest = interest;
	}

	public List<TNTAdvSettleFeeItem> getSettleFeeList() {
		return settleFeeList;
	}

	public void setSettleFeeList(List<TNTAdvSettleFeeItem> settleFeeList) {
		this.settleFeeList = settleFeeList;
	}

	public BigDecimal getTotalCutAmt() {
		return totalCutAmt;
	}

	public void setTotalCutAmt(BigDecimal totalCutAmt) {
		this.totalCutAmt = totalCutAmt;
	}

	public String getRespCode() {
		return respCode;
	}

	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}

	public String getRespDesc() {
		return respDesc;
	}

	public void setRespDesc(String respDesc) {
		this.respDesc = respDesc;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public BigDecimal getTxnFeeAmt() {
		return txnFeeAmt;
	}

	public void setTxnFeeAmt(BigDecimal txnFeeAmt) {
		this.txnFeeAmt = txnFeeAmt;
	}

	public BigDecimal getFlexReduceAmt() {
		return flexReduceAmt;
	}

	public void setFlexReduceAmt(BigDecimal flexReduceAmt) {
		this.flexReduceAmt = flexReduceAmt;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getApplyNo() {
		return applyNo;
	}

	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}

	public BigDecimal getRepayAmt() {
		return repayAmt;
	}

	public void setRepayAmt(BigDecimal repayAmt) {
		this.repayAmt = repayAmt;
	}

}
