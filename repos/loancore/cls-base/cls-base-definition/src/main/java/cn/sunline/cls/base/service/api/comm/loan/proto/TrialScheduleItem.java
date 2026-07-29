/**
 * 
 */
package cn.sunline.cls.base.service.api.comm.loan.proto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 试算新还款计划成分
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class TrialScheduleItem {
	/*
	 * 期数
	 */
	@JsonProperty
	protected Integer termNo;
	/*
	 * 本金
	 */
	@JsonProperty
	protected BigDecimal termPrin;
	/*
	 * 利息
	 */
	@JsonProperty
	protected BigDecimal termInt;
	/*
	 * 总期款
	 */
	@JsonProperty
	protected BigDecimal termTotalAmt;
	/*
	 * 到期还款日
	 */
	@JsonProperty
	protected BigDecimal pmtDueDate;
	/*
	 * 期供费用列表
	 */
	@JsonProperty
	protected List<TrialScheduleFee> termFeeList;
	public Integer getTermNo() {
		return termNo;
	}
	public BigDecimal getTermPrin() {
		return termPrin;
	}
	public BigDecimal getTermInt() {
		return termInt;
	}
	public BigDecimal getTermTotalAmt() {
		return termTotalAmt;
	}
	public BigDecimal getPmtDueDate() {
		return pmtDueDate;
	}
	public List<TrialScheduleFee> getTermFeeList() {
		return termFeeList;
	}
	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}
	public void setTermPrin(BigDecimal termPrin) {
		this.termPrin = termPrin;
	}
	public void setTermInt(BigDecimal termInt) {
		this.termInt = termInt;
	}
	public void setTermTotalAmt(BigDecimal termTotalAmt) {
		this.termTotalAmt = termTotalAmt;
	}
	public void setPmtDueDate(BigDecimal pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}
	public void setTermFeeList(List<TrialScheduleFee> termFeeList) {
		this.termFeeList = termFeeList;
	}
}
