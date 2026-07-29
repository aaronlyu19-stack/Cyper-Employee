package cn.sunline.cls.base.service.api.comm.loan.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 新余额成分信息
 * 被引用服务列表:</br>
 * {ContractInfo} 合同详情</br>
 * 
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:31:47
 */
@ApiModel(value="余额成分信息")
public class LoanBnpNewItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 余额成分代码
	 */
	@JsonProperty
	@ApiModelProperty(value="余额成分代码")
	private String bnpType;
	/**
	 * 余额成分名称
	 */
	@JsonProperty
	@ApiModelProperty(value="余额成分名称")
	private String bnpName;
	/**
	 * 当前余额
	 */
	@JsonProperty
	@ApiModelProperty(value="当前余额")
	private BigDecimal overDueAmt;
	/**
	 * 应还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="应还金额")
	private BigDecimal schdAmt;
	/**
	 * 应还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="应还金额")
	private BigDecimal schdTotAmt;
	/**
	 * 退货金额
	 */
	@JsonProperty
	@ApiModelProperty(value="退货金额")
	private BigDecimal refundAmt;
	/**
	 * 已还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="已还金额")
	private BigDecimal paidAmt;
	/**
	 * 未还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="未还金额")
	private BigDecimal unpaidAmt;
	/**
	 * 调整金额
	 */
	@JsonProperty
	@ApiModelProperty(value="调整金额")
	private BigDecimal adjAmt;
	/**
	 * 优惠金额
	 */
	@JsonProperty
	@ApiModelProperty(value="优惠金额")
	private BigDecimal couponAmt;
	/**
	 * 减免金额
	 */
	@JsonProperty
	@ApiModelProperty(value="减免金额")
	private BigDecimal wavAmt;
	/**
	 * 应返现金额
	 */
	@JsonProperty
	@ApiModelProperty(value="应返现金额")
	private BigDecimal schdTotRebateAmt;
	/**
	 * 未返现金额
	 */
	@JsonProperty
	@ApiModelProperty(value="未返现金额")
	private BigDecimal leftRebateAmt;
	/**
	 * 已返现金额
	 */
	@JsonProperty
	@ApiModelProperty(value="已返现金额")
	private BigDecimal rebatedAmt;
	/**
	 * 原始放款金额
	 */
	@JsonProperty
	@ApiModelProperty(value="原始放款金额")
	private BigDecimal origSchdAmt;
	/**
	 * 原始返现金额
	 */
	@JsonProperty
	@ApiModelProperty(value="原始返现金额")
	private BigDecimal origRebateAmt;
	
	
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
	public BigDecimal getOverDueAmt() {
		return overDueAmt;
	}
	public void setOverDueAmt(BigDecimal overDueAmt) {
		this.overDueAmt = overDueAmt;
	}
	public BigDecimal getSchdAmt() {
		return schdAmt;
	}
	public void setSchdAmt(BigDecimal schdAmt) {
		this.schdAmt = schdAmt;
	}
	public BigDecimal getSchdTotAmt() {
		return schdTotAmt;
	}
	public void setSchdTotAmt(BigDecimal schdTotAmt) {
		this.schdTotAmt = schdTotAmt;
	}
	public BigDecimal getRefundAmt() {
		return refundAmt;
	}
	public void setRefundAmt(BigDecimal refundAmt) {
		this.refundAmt = refundAmt;
	}
	public BigDecimal getPaidAmt() {
		return paidAmt;
	}
	public void setPaidAmt(BigDecimal paidAmt) {
		this.paidAmt = paidAmt;
	}
	public BigDecimal getUnpaidAmt() {
		return unpaidAmt;
	}
	public void setUnpaidAmt(BigDecimal unpaidAmt) {
		this.unpaidAmt = unpaidAmt;
	}
	public BigDecimal getAdjAmt() {
		return adjAmt;
	}
	public void setAdjAmt(BigDecimal adjAmt) {
		this.adjAmt = adjAmt;
	}
	public BigDecimal getCouponAmt() {
		return couponAmt;
	}
	public void setCouponAmt(BigDecimal couponAmt) {
		this.couponAmt = couponAmt;
	}
	public BigDecimal getWavAmt() {
		return wavAmt;
	}
	public void setWavAmt(BigDecimal wavAmt) {
		this.wavAmt = wavAmt;
	}

	public BigDecimal getSchdTotRebateAmt() {
		return schdTotRebateAmt;
	}

	public void setSchdTotRebateAmt(BigDecimal schdTotRebateAmt) {
		this.schdTotRebateAmt = schdTotRebateAmt;
	}

	public BigDecimal getLeftRebateAmt() {
		return leftRebateAmt;
	}

	public void setLeftRebateAmt(BigDecimal leftRebateAmt) {
		this.leftRebateAmt = leftRebateAmt;
	}

	public BigDecimal getRebatedAmt() {
		return rebatedAmt;
	}

	public void setRebatedAmt(BigDecimal rebatedAmt) {
		this.rebatedAmt = rebatedAmt;
	}

	public BigDecimal getOrigSchdAmt() {
		return origSchdAmt;
	}

	public void setOrigSchdAmt(BigDecimal origSchdAmt) {
		this.origSchdAmt = origSchdAmt;
	}

	public BigDecimal getOrigRebateAmt() {
		return origRebateAmt;
	}

	public void setOrigRebateAmt(BigDecimal origRebateAmt) {
		this.origRebateAmt = origRebateAmt;
	}
}
