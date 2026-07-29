package cn.sunline.cls.base.facility.loan.action.term;

import cn.sunline.cls.base.facility.context.LoanInfo;

public interface ITermBuilder {
	public void build(LoanInfo info, BuildInfo buildInfo, boolean isTrial);
}
