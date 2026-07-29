/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 贷款形态变更试算公共响应体
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class AdvanceTrailResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/*
	 * 合同号
	 */
	@JsonProperty
	protected String contrNo;
	/*
	 * 交易手续费
	 */
	@JsonProperty
	protected BigDecimal txnFeeAmt;
	/*
	 * 灵活还款包节省手续费
	 */
	@JsonProperty
	protected BigDecimal flexReduceAmt;
	/*
	 * 借据号
	 */
	@JsonProperty
	protected String billNo;

	/**
	 * 申请件单号
	 */
	@JsonProperty
	protected String applyNo;

	public BigDecimal getFlexReduceAmt() {
		return flexReduceAmt;
	}

	public void setFlexReduceAmt(BigDecimal flexReduceAmt) {
		this.flexReduceAmt = flexReduceAmt;
	}

	public BigDecimal getTxnFeeAmt() {
		return txnFeeAmt;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public void setTxnFeeAmt(BigDecimal txnFeeAmt) {
		this.txnFeeAmt = txnFeeAmt;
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
}
