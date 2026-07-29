package cn.sunline.cls.own.service.api.tnt.proto;

import java.util.List;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 展期试算响应体
 * 
 * @author Lisy
 * @version 1.0 
 */
public class TNTLoanExtendResp extends AdvanceTrailResp{
	private static final long serialVersionUID = 1L;
	
	@JsonProperty
	private List<LoanTermItem> termList;

	public List<LoanTermItem> getTermList() {
		return termList;
	}

	public void setTermList(List<LoanTermItem> termList) {
		this.termList = termList;
	}
}
