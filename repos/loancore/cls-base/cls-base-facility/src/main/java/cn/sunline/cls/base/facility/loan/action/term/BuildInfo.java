package cn.sunline.cls.base.facility.loan.action.term;

import java.math.BigDecimal;
import java.util.Date;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import cn.sunline.cls.base.facility.attach.LoanDefItem;
import cn.sunline.cls.param.enums.RatePeriod;
/**
 * 还款计划创建参数
 * @author liruilin
 *
 */
public class BuildInfo {
	
	/**
	 * 本金
	 */
	protected BigDecimal prin;

	/**
	 * 首个周期日
	 */
	protected Date firstCycleDate;

	/**
	 * 创建起始期数
	 */
	protected int beginTermNo;


	/**
	 * 获取计算本金利息buildInfo
	 * @param prin
	 * @param rate
	 * @param ratePeriod
	 * @param beginDate
	 * @param cycleDate
	 * @param addTerms
	 * @param beginTermNo
	 * @return
	 */
	public static BuildInfo4Calc buildInfo(BigDecimal prin, BigDecimal rate, RatePeriod ratePeriod, Date beginDate, Date cycleDate, int addTerms, int beginTermNo) {
		BuildInfo4Calc info = new BuildInfo4Calc();
		info.setPrin(prin);
		info.setRate(rate);
		info.setRatePeriod(ratePeriod);
		info.setBeginDate(beginDate);
		info.setFirstCycleDate(cycleDate);
		info.setAddTerms(addTerms);
		info.setBeginTermNo(beginTermNo);
		return info;
	}

	/**
	 * 获取计算本金利息buildInfo 指定loanDefItem
	 * @param prin
	 * @param rate
	 * @param ratePeriod
	 * @param beginDate
	 * @param cycleDate
	 * @param addTerms
	 * @param beginTermNo
	 * @param item
	 * @return
	 */
	public static BuildInfo4Calc buildInfo(BigDecimal prin, BigDecimal rate, RatePeriod ratePeriod, Date beginDate, Date cycleDate, int addTerms, int beginTermNo, LoanDefItem item) {
		BuildInfo4Calc info = BuildInfo.buildInfo(prin, rate, ratePeriod, beginDate, cycleDate, addTerms, beginTermNo);
		info.setLoanDefItem(item == null ? new LoanDefItem() : item);
		return info;
	}

	/**
	 * 计算好的本金利息创建term
	 * 
	 * @param prin
	 * @param interest
	 * @param cycleDate
	 * @param beginTermNo
	 * @return
	 */
	public static BuildInfo4FixAmt buildInfo(BigDecimal prin, BigDecimal interest, Date cycleDate, int beginTermNo) {
		BuildInfo4FixAmt info = new BuildInfo4FixAmt();
		info.setPrin(prin);
		info.setFirstCycleDate(cycleDate);
		info.setBeginTermNo(beginTermNo);
		info.setInterest(interest);
		return info;
	}
	
	public BigDecimal getPrin() {
		return prin;
	}

	public void setPrin(BigDecimal prin) {
		this.prin = prin;
	}

	public Date getFirstCycleDate() {
		return firstCycleDate;
	}

	public void setFirstCycleDate(Date firstCycleDate) {
		this.firstCycleDate = firstCycleDate;
	}

	public int getBeginTermNo() {
		return beginTermNo;
	}

	public void setBeginTermNo(int beginTermNo) {
		this.beginTermNo = beginTermNo;
	}
	

	@Override
	public String toString() {
		return ReflectionToStringBuilder.reflectionToString(this, ToStringStyle.SIMPLE_STYLE);

	}
}
