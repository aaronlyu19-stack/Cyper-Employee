package cn.sunline.cls.own.service.api.tfm.proto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * @author Lisy
 * @version 1.0 
 */
public class TFMCycleDayResp extends RespInfo{
	private static final long serialVersionUID = 1L;

	/**
	 * 合同号
	 */
	@NotBlank(message = "合同号不能为空")
	@JsonProperty
	private String contrNo;

	/**
	 * 借据号
	 */
	@NotBlank(message = "借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 变更还款日手续费
	 */
	@JsonProperty
	private BigDecimal txnFee;
	
	/**
	 * 灵活还款包减免费用
	 */
	@JsonProperty
	private BigDecimal flexReduceFee;
	
	/**
	 * 下一账单日
	 */
	@JsonProperty
	private String nextCycleDay;

	public String getBillNo() {
		return billNo;
	}

	public BigDecimal getTxnFee() {
		return txnFee;
	}

	public BigDecimal getFlexReduceFee() {
		return flexReduceFee;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public void setTxnFee(BigDecimal txnFee) {
		this.txnFee = txnFee;
	}

	public void setFlexReduceFee(BigDecimal flexReduceFee) {
		this.flexReduceFee = flexReduceFee;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getNextCycleDay() {
		return nextCycleDay;
	}

	public void setNextCycleDay(String nextCycleDay) {
		this.nextCycleDay = nextCycleDay;
	}
}
