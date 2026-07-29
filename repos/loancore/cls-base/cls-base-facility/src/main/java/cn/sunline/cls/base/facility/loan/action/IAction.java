package cn.sunline.cls.base.facility.loan.action;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;

/**
 * 贷后变更动作
 * @author liruilin
 */
public interface IAction {
	
	void excute(LoanInfo info, ITermBuilder builder);
	
	void trial(LoanInfo info, ITermBuilder builder);
	
}
