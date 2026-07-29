/**
 * 
 */
package cn.sunline.feignclient.model.tnq;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 接口罚金费用定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class MulctFeeDefFeign {
	/*
	 * 天数
	 */
	@JsonProperty
	protected Integer days;
	/*
	 *罚金费率
	*/
	@JsonProperty
	protected BigDecimal mulctFeeRate;
	/*
	 *罚金附加费
	*/
	@JsonProperty
	protected Integer mulctFeeVal;
	
	
	
	public Integer getDays() {
		return days;
	}
	public BigDecimal getMulctFeeRate() {
		return mulctFeeRate;
	}
	public Integer getMulctFeeVal() {
		return mulctFeeVal;
	}
	public void setDays(Integer days) {
		this.days = days;
	}
	public void setMulctFeeRate(BigDecimal mulctFeeRate) {
		this.mulctFeeRate = mulctFeeRate;
	}
	public void setMulctFeeVal(Integer mulctFeeVal) {
		this.mulctFeeVal = mulctFeeVal;
	}
}
