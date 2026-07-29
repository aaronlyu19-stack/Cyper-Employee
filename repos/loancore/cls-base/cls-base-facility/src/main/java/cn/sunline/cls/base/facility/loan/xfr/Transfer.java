package cn.sunline.cls.base.facility.loan.xfr;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;

public abstract class Transfer {
	
	public abstract boolean cycleDayXfr(LoanInfo info, ClsTerm xfrTerm);

	public abstract ClsTerm cycleDayXfrClsTerm(LoanInfo info, ClsTerm xfrTerm);

	public abstract ClsTerm overDayXfrClsTerm(LoanInfo info, ClsTerm overTerm);
}
