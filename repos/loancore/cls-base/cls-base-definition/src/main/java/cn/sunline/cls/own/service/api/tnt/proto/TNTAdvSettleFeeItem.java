/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 结清费用
 * 
 * @author Lisy
 * @date 2017年3月16日
 * @version 1.0 
 */
public class TNTAdvSettleFeeItem {
	/*
	 *结清费用代码
	*/
	@JsonProperty
	protected String settleFeeCode;
	/*
	 *结清费用金额
	*/
	@JsonProperty
	protected BigDecimal settleFeeSum;
	public String getSettleFeeCode() {
		return settleFeeCode;
	}
	public BigDecimal getSettleFeeSum() {
		return settleFeeSum;
	}
	public void setSettleFeeCode(String settleFeeCode) {
		this.settleFeeCode = settleFeeCode;
	}
	public void setSettleFeeSum(BigDecimal settleFeeSum) {
		this.settleFeeSum = settleFeeSum;
	}
}
