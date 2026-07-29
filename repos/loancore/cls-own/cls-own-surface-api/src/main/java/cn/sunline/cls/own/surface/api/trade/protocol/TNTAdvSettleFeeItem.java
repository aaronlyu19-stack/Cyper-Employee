/**
 * 
 */
package cn.sunline.cls.own.surface.api.trade.protocol;

import java.math.BigDecimal;

/** 
 * 结清费用
 * copy by huangzewen
 */
public class TNTAdvSettleFeeItem {
	/*
	 *结清费用代码
	*/
	protected String settleFeeCode;
	/*
	 *结清费用金额
	*/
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
