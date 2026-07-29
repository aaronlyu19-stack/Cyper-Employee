package cn.sunline.cls.param.enums;

import java.util.Arrays;
import java.util.List;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 还款方式
 * 
 * @author yuyang
 */
@EnumInfo({
	"AP|等额本金",
	"AI|等额本息",
	"XF|等本等费",
	"IF|先息后本",
	"OT|一次性还本付息",
//	"PP|分期还本"
})
public enum RepayMethod {

	/**
	 * 随借随还账单制 at Any Time
	 */
	AT("随借随还账单制", TermType.J, TermType.L, LoanAction.A, LoanAction.R),
	/**
	 * 等额本金 Average Principal
	 */
	AP("等额本金", TermType.P, TermType.Q, LoanAction.A, LoanAction.C, LoanAction.E, LoanAction.K, LoanAction.R, LoanAction.S, LoanAction.T, LoanAction.W),
	/**
	 * 等额本息 Average Interest
	 */
	AI("等额本息", TermType.P, TermType.Q, LoanAction.A, LoanAction.C, LoanAction.E, LoanAction.K, LoanAction.R, LoanAction.S, LoanAction.T, LoanAction.W),
	/**
	 * 等本等费
	 */
	XF("等本等费", TermType.P, TermType.Q, LoanAction.A, LoanAction.C, LoanAction.E, LoanAction.K, LoanAction.R, LoanAction.S, LoanAction.T, LoanAction.W),
	/**
	 * 先息后本 Interest First
	 */
	IF("先息后本", TermType.P, TermType.Q, LoanAction.A, LoanAction.C, LoanAction.E, LoanAction.K, LoanAction.R, LoanAction.S, LoanAction.T, LoanAction.W),
	/**
	 * 一次性还本付息 One Time
	 */
	OT("一次性还本付息", TermType.P, TermType.Q, LoanAction.A, LoanAction.R, LoanAction.S, LoanAction.T, LoanAction.W),
	/**
	 * 分期还本 Proportional Principal
	 */
	PP("分期还本", TermType.P, TermType.Q, LoanAction.A, LoanAction.R, LoanAction.S, LoanAction.T, LoanAction.W)
	;
	
	
	private String description;
	private TermType xfrOut;
	private TermType xfrIn;
	private List<LoanAction> supportActions;
	
	private RepayMethod(String description, TermType xfrOut, TermType xfrIn, LoanAction... supportActions){
		this.description = description;
		this.xfrOut = xfrOut;
		this.xfrIn = xfrIn;
		this.supportActions = Arrays.asList(supportActions);
	}
	
	public String getDescription() {
		return description;
	}
	
	public TermType getXfrOut() {
		return xfrOut;
	}
	
	public TermType getXfrIn() {
		return xfrIn;
	}
	
	public boolean support(LoanAction action) {
		return supportActions.contains(action);
	}
}
