package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;

public class ClsBnpItemer {
	/**
	 * 余额成分代码
	 */
	private String bnpType;
	/**
	 * 余额成分名称
	 */
	private String bnpName;
	/**
	 * 当前余额
	 */
	private BigDecimal overDueAmt;
	/**
	 * 应还金额
	 */
	private BigDecimal schdAmt;
	/**
	 * 已还金额
	 */
	private BigDecimal paidAmt;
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
	public BigDecimal getPaidAmt() {
		return paidAmt;
	}
	public void setPaidAmt(BigDecimal paidAmt) {
		this.paidAmt = paidAmt;
	}
}
