package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;
import java.util.List;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * @author Lisy
 * @date 2017年8月24日
 * @version 1.0 
 */
public class TNTShrinkResp extends AdvanceTrailResp{
	private static final long serialVersionUID = 1L;
	/**
	 * 总还款金额
	 */
	@JsonProperty
	private BigDecimal repayAmt;
	/**
	 * 还本金金额
	 */
	@JsonProperty
	private BigDecimal repayPrin;
	/**
	 * 还利息金额
	 */
	@JsonProperty
	private BigDecimal repayInt;
	/**
	 * 试算后期供列表
	 */
	@JsonProperty
	private List<LoanTermItem> termList;

	public BigDecimal getRepayAmt() {
		return repayAmt;
	}

	public BigDecimal getRepayPrin() {
		return repayPrin;
	}

	public BigDecimal getRepayInt() {
		return repayInt;
	}

	public void setRepayAmt(BigDecimal repayAmt) {
		this.repayAmt = repayAmt;
	}

	public void setRepayPrin(BigDecimal repayPrin) {
		this.repayPrin = repayPrin;
	}

	public void setRepayInt(BigDecimal repayInt) {
		this.repayInt = repayInt;
	}

	public List<LoanTermItem> getTermList() {
		return termList;
	}

	public void setTermList(List<LoanTermItem> termList) {
		this.termList = termList;
	}
}
