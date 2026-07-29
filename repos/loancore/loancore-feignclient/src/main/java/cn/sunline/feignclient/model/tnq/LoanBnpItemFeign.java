package cn.sunline.feignclient.model.tnq;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;


/**
 * 余额成分信息
 * 被引用服务列表:</br>
 * {ContractInfo} 合同详情</br>
 * 
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:31:47
 */
public class LoanBnpItemFeign implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 余额成分代码
	 */
	@JsonProperty
	private String bnpType;
	/**
	 * 余额成分名称
	 */
	@JsonProperty
	private String bnpName;
	/**
	 * 当前余额
	 */
	@JsonProperty
	private Integer overDueAmt;
	/**
	 * 应还金额
	 */
	@JsonProperty
	private Integer schdAmt;
	/**
	 * 应还金额
	 */
	@JsonProperty
	private Integer schdTotAmt;
	/**
	 * 退货金额
	 */
	@JsonProperty
	private Integer refundAmt;
	/**
	 * 已还金额
	 */
	@JsonProperty
	private Integer paidAmt;
	/**
	 * 未还金额
	 */
	@JsonProperty
	private Integer unpaidAmt;
	/**
	 * 调整金额
	 */
	@JsonProperty
	private Integer adjAmt;
	/**
	 * 优惠金额
	 */
	@JsonProperty
	private Integer couponAmt;
	/**
	 * 减免金额
	 */
	@JsonProperty
	private Integer wavAmt;

	/**
	 * 应返现金额
	 */
	@JsonProperty
	@ApiModelProperty(value="应返现金额")
	private Integer schdTotRebateAmt;
	/**
	 * 未返现金额
	 */
	@JsonProperty
	@ApiModelProperty(value="未返现金额")
	private Integer leftRebateAmt;
	/**
	 * 已返现基恩
	 */
	@JsonProperty
	@ApiModelProperty(value="已返现基恩")
	private Integer rebatedAmt;
	
	
	public String getBnpType() {
		return bnpType;
	}
	public void setBnpType(String bnpType) {
		this.bnpType = bnpType;
	}
	public String getBnpName() {
		return bnpName;
	}
	public void setBnpName(String bnpName) {
		this.bnpName = bnpName;
	}
	public Integer getOverDueAmt() {
		return overDueAmt;
	}
	public void setOverDueAmt(Integer overDueAmt) {
		this.overDueAmt = overDueAmt;
	}
	public Integer getSchdAmt() {
		return schdAmt;
	}
	public void setSchdAmt(Integer schdAmt) {
		this.schdAmt = schdAmt;
	}
	public Integer getSchdTotAmt() {
		return schdTotAmt;
	}
	public void setSchdTotAmt(Integer schdTotAmt) {
		this.schdTotAmt = schdTotAmt;
	}
	public Integer getRefundAmt() {
		return refundAmt;
	}
	public void setRefundAmt(Integer refundAmt) {
		this.refundAmt = refundAmt;
	}
	public Integer getPaidAmt() {
		return paidAmt;
	}
	public void setPaidAmt(Integer paidAmt) {
		this.paidAmt = paidAmt;
	}
	public Integer getUnpaidAmt() {
		return unpaidAmt;
	}
	public void setUnpaidAmt(Integer unpaidAmt) {
		this.unpaidAmt = unpaidAmt;
	}
	public Integer getAdjAmt() {
		return adjAmt;
	}
	public void setAdjAmt(Integer adjAmt) {
		this.adjAmt = adjAmt;
	}
	public Integer getCouponAmt() {
		return couponAmt;
	}
	public void setCouponAmt(Integer couponAmt) {
		this.couponAmt = couponAmt;
	}
	public Integer getWavAmt() {
		return wavAmt;
	}
	public void setWavAmt(Integer wavAmt) {
		this.wavAmt = wavAmt;
	}

	public Integer getSchdTotRebateAmt() {
		return schdTotRebateAmt;
	}

	public void setSchdTotRebateAmt(Integer schdTotRebateAmt) {
		this.schdTotRebateAmt = schdTotRebateAmt;
	}

	public Integer getLeftRebateAmt() {
		return leftRebateAmt;
	}

	public void setLeftRebateAmt(Integer leftRebateAmt) {
		this.leftRebateAmt = leftRebateAmt;
	}

	public Integer getRebatedAmt() {
		return rebatedAmt;
	}

	public void setRebatedAmt(Integer rebatedAmt) {
		this.rebatedAmt = rebatedAmt;
	}
}
