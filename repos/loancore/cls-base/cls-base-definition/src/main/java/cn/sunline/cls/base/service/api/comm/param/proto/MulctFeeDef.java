/**
 * 
 */
package cn.sunline.cls.base.service.api.comm.param.proto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/** 
 * 接口罚金费用定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel(value="接口罚金费用定义")
public class MulctFeeDef {
	/*
	 * 天数
	 */
	@ApiModelProperty(value="天数")
	@JsonProperty
	protected Integer days;
	/*
	 *罚金费率
	*/
	@ApiModelProperty(value="罚金费率")
	@JsonProperty
	protected BigDecimal mulctFeeRate;
	/*
	 *罚金附加费
	*/
	@ApiModelProperty(value="罚金附加费")
	@JsonProperty
	protected BigDecimal mulctFeeVal;
	
	
	
	public Integer getDays() {
		return days;
	}
	public BigDecimal getMulctFeeRate() {
		return mulctFeeRate;
	}
	public BigDecimal getMulctFeeVal() {
		return mulctFeeVal;
	}
	public void setDays(Integer days) {
		this.days = days;
	}
	public void setMulctFeeRate(BigDecimal mulctFeeRate) {
		this.mulctFeeRate = mulctFeeRate;
	}
	public void setMulctFeeVal(BigDecimal mulctFeeVal) {
		this.mulctFeeVal = mulctFeeVal;
	}
}
