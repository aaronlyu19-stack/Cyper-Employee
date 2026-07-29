/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 提前结清响应体
 * 
 * @author Lisy
 * @date 2017年3月16日
 * @version 1.0
 */
public class TNTAdvSettleResp extends AdvanceTrailResp {

	private static final long serialVersionUID = 1L;

	/*
	 * 结清本金
	 */
	@JsonProperty
	protected BigDecimal principal;
	/*
	 * 结清利息
	 */
	@JsonProperty
	protected BigDecimal interest;
	/*
	 * 结清费用列表
	 */
	@JsonProperty
	protected List<TNTAdvSettleFeeItem> settleFeeList;
	/*
	 * 扣款总额
	 */
	@JsonProperty
	protected BigDecimal totalCutAmt;

	public BigDecimal getTotalCutAmt() {
		return totalCutAmt;
	}

	public void setTotalCutAmt(BigDecimal totalCutAmt) {
		this.totalCutAmt = totalCutAmt;
	}

	public BigDecimal getPrincipal() {
		return principal;
	}

	public BigDecimal getInterest() {
		return interest;
	}

	public List<TNTAdvSettleFeeItem> getSettleFeeList() {
		return settleFeeList;
	}

	public void setPrincipal(BigDecimal principal) {
		this.principal = principal;
	}

	public void setInterest(BigDecimal interest) {
		this.interest = interest;
	}

	public void setSettleFeeList(List<TNTAdvSettleFeeItem> settleFeeList) {
		this.settleFeeList = settleFeeList;
	}
}
