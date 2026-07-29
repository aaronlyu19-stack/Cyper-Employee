package cn.sunline.cls.base.facility.loan.action.term;

import java.math.BigDecimal;

/**
 * 还款计划创建参数
 * @author liruilin
 *
 */
public class BuildInfo4FixAmt extends BuildInfo{
	
	/**
	 * 利息
	 */
	private BigDecimal interest;

	public BigDecimal getInterest() {
		return interest;
	}
	
	public void setInterest(BigDecimal interest) {
		this.interest = interest;
	}

}
