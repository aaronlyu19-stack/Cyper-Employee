/**
 * 
 */
package cn.sunline.feignclient.model.tnq;

import cn.sunline.cls.param.enums.LoanAction;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 灵活还款服务包费定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class FlexServiceFeeDefFeign extends ServiceFeeDefItemFeign{
	/*
	 *支持服务
	*/
	@JsonProperty
	protected List<LoanAction> supportLoanAction;

	public List<LoanAction> getLoanAction() {
		return supportLoanAction;
	}

	public void setLoanAction(List<LoanAction> supportLoanAction) {
		this.supportLoanAction = supportLoanAction;
	}
}
