/**
 * 
 */
package cn.sunline.cls.base.service.api.comm.param.proto;

import cn.sunline.cls.param.enums.BucketRadix;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 接口滞纳金定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel("接口滞纳金定义请求对象")
public class LateFeeDef {
	/*
	 *滞纳金基数
	*/
	@ApiModelProperty("滞纳金基数 INIT_PRIN|总本金 REMAIN_PRIN|未到期本金 OVER_DUE_PRIN|逾期本金 UNPAID_PRIN|未还总本金 SCHD_PRIN|当期应还本金 SCHD_PRIN_INT|当期应还本息 CTD_PRIN|当期未还本金 CTD_PRIN_INT|当期未还本息 CTD_PRIN_INT_FEE|当期未还本息费 ZERO|无")
	@JsonProperty
	protected BucketRadix lateFeeRadix;
	/*
	 *滞纳金比例
	*/
	@ApiModelProperty("滞纳金比例")
	@JsonProperty
	protected BigDecimal lateFeeRate;
	/*
	 *滞纳金附加费
	*/
	@ApiModelProperty("滞纳金附加费")
	@JsonProperty
	protected BigDecimal lateFeeVal;
	/*
	 *单笔金额上限
	*/
	@ApiModelProperty("单笔金额上限")
	@JsonProperty
	protected BigDecimal maxAmt;
	/*
	 *单笔金额下限
	*/
	@ApiModelProperty("单笔金额下限")
	@JsonProperty
	protected BigDecimal minAmt;
	public BucketRadix getLateFeeRadix() {
		return lateFeeRadix;
	}
	public void setLateFeeRadix(BucketRadix lateFeeRadix) {
		this.lateFeeRadix = lateFeeRadix;
	}
	public BigDecimal getLateFeeRate() {
		return lateFeeRate;
	}
	public void setLateFeeRate(BigDecimal lateFeeRate) {
		this.lateFeeRate = lateFeeRate;
	}
	public BigDecimal getLateFeeVal() {
		return lateFeeVal;
	}
	public void setLateFeeVal(BigDecimal lateFeeVal) {
		this.lateFeeVal = lateFeeVal;
	}
	public BigDecimal getMaxAmt() {
		return maxAmt;
	}
	public void setMaxAmt(BigDecimal maxAmt) {
		this.maxAmt = maxAmt;
	}
	public BigDecimal getMinAmt() {
		return minAmt;
	}
	public void setMinAmt(BigDecimal minAmt) {
		this.minAmt = minAmt;
	}
}
