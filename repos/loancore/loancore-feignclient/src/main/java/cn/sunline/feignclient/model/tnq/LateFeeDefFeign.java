/**
 * 
 */
package cn.sunline.feignclient.model.tnq;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.BucketRadix;


/** 
 * 接口滞纳金定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class LateFeeDefFeign {
	/*
	 *滞纳金基数
	*/
	@JsonProperty
	protected BucketRadix lateFeeRadix;
	/*
	 *滞纳金比例
	*/
	@JsonProperty
	protected BigDecimal lateFeeRate;
	/*
	 *滞纳金附加费
	*/
	@JsonProperty
	protected Integer lateFeeVal;
	/*
	 *单笔金额上限
	*/
	@JsonProperty
	protected Integer maxAmt;
	/*
	 *单笔金额下限
	*/
	@JsonProperty
	protected Integer minAmt;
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
	public Integer getLateFeeVal() {
		return lateFeeVal;
	}
	public void setLateFeeVal(Integer lateFeeVal) {
		this.lateFeeVal = lateFeeVal;
	}
	public Integer getMaxAmt() {
		return maxAmt;
	}
	public void setMaxAmt(Integer maxAmt) {
		this.maxAmt = maxAmt;
	}
	public Integer getMinAmt() {
		return minAmt;
	}
	public void setMinAmt(Integer minAmt) {
		this.minAmt = minAmt;
	}
}
