package cn.sunline.cls.own.service.api.tnt.proto;

import java.util.List;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * @author Lisy
 * @version 1.0 
 */
public class TNTCycleDayResp extends AdvanceTrailResp{
	private static final long serialVersionUID = 1L;
	/**
	 * 下一账单日
	 */
	@JsonProperty
	private String nextCycleDay;
	
	/**
	 * 变更后还款计划
	 */
	@JsonProperty
	private List<LoanTermItem> termList;

	public List<LoanTermItem> getTermList() {
		return termList;
	}

	public void setTermList(List<LoanTermItem> termList) {
		this.termList = termList;
	}

	public String getNextCycleDay() {
		return nextCycleDay;
	}

	public void setNextCycleDay(String nextCycleDay) {
		this.nextCycleDay = nextCycleDay;
	}
}
