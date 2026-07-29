package cn.sunline.cls.base.facility.loan.action.term;

import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.base.facility.attach.LoanDefItem;
import cn.sunline.cls.param.enums.RatePeriod;

/**
 * 还款计划创建参数
 * @author liruilin
 *
 */
public class BuildInfo4Calc extends BuildInfo{

	/**
	 * 利率
	 */
	protected BigDecimal rate;
	
	/**
	 * 利率单位
	 */
	protected RatePeriod ratePeriod;

	/**
	 * 起始日期
	 */
	protected Date beginDate;
	
	/**
	 * 创建term数目
	 */
	protected int addTerms;

	/**
	 * 额外loan定义
	 */
	protected LoanDefItem loanDefItem;
	

	/**
	 * 利息
	 */
	private BigDecimal interest;

	public BigDecimal getPrin() {
		return prin;
	}

	public void setPrin(BigDecimal prin) {
		this.prin = prin;
	}

	public BigDecimal getRate() {
		return rate;
	}

	public void setRate(BigDecimal rate) {
		this.rate = rate;
	}

	public RatePeriod getRatePeriod() {
		return ratePeriod;
	}

	public void setRatePeriod(RatePeriod ratePeriod) {
		this.ratePeriod = ratePeriod;
	}

	public Date getFirstCycleDate() {
		return firstCycleDate;
	}

	public void setFirstCycleDate(Date firstCycleDate) {
		this.firstCycleDate = firstCycleDate;
	}

	public Date getBeginDate() {
		return beginDate;
	}

	public void setBeginDate(Date beginDate) {
		this.beginDate = beginDate;
	}

	public int getAddTerms() {
		return addTerms;
	}

	public void setAddTerms(int addTerms) {
		this.addTerms = addTerms;
	}

	public int getBeginTermNo() {
		return beginTermNo;
	}

	public void setBeginTermNo(int beginTermNo) {
		this.beginTermNo = beginTermNo;
	}
	
	public BigDecimal getInterest() {
		return interest;
	}
	
	public void setInterest(BigDecimal interest) {
		this.interest = interest;
	}

	public LoanDefItem getLoanDefItem() {
		return loanDefItem;
	}

	public void setLoanDefItem(LoanDefItem loanDefItem) {
		this.loanDefItem = loanDefItem;
	}
}
