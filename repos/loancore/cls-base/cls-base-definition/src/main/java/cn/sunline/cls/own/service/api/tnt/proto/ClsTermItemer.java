package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;
import java.util.Date;

public class ClsTermItemer {

	/**
	 * 期数
	 */
	private Integer termNo;
	/**
	 * 到期还款日
	 */
	private Date pmtDueDate;
	/**
	 * 期供状态
	 */
	private String termStatus;
	/**
	 * 当前余额
	 */
	private BigDecimal overDueAmt;
	public Integer getTermNo() {
		return termNo;
	}
	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}
	public Date getPmtDueDate() {
		return pmtDueDate;
	}
	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}
	public String getTermStatus() {
		return termStatus;
	}
	public void setTermStatus(String termStatus) {
		this.termStatus = termStatus;
	}
	public BigDecimal getOverDueAmt() {
		return overDueAmt;
	}
	public void setOverDueAmt(BigDecimal overDueAmt) {
		this.overDueAmt = overDueAmt;
	}
}
