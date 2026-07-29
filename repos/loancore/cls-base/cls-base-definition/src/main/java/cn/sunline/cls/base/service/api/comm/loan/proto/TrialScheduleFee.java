/**
 * 
 */
package cn.sunline.cls.base.service.api.comm.loan.proto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 试算新还款计划费用结构体
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class TrialScheduleFee {
	/*
	 * 费用代码
	 */
	@JsonProperty
	protected String feeCode;
	/*
	 * 费用金额
	 */
	@JsonProperty
	protected BigDecimal feeSum;

	public String getFeeCode() {
		return feeCode;
	}

	public BigDecimal getFeeSum() {
		return feeSum;
	}

	public void setFeeCode(String feeCode) {
		this.feeCode = feeCode;
	}

	public void setFeeSum(BigDecimal feeSum) {
		this.feeSum = feeSum;
	}

}
