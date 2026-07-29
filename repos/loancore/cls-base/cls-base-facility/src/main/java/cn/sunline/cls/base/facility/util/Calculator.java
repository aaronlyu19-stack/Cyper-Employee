package cn.sunline.cls.base.facility.util;

import static cn.sunline.cls.base.facility.constants.Constants.CALC_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.MID_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE_ZERO;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * loan的计算器
 * 
 * @author yuyang
 */
public class Calculator {
	
	private static final String RATE_PERIOD_ERROR = "利率计量期限错误: ";
	private static final int YEAR_MONTH = 12;
	
	/**
	 * 计算日利率
	 * 从loan到term的利率计算, 处理客户浮动利率
	 * 
	 * @param rate
	 * @param ratePeriod
	 * @param floatRate
	 * @return
	 */
	public static BigDecimal calcDayIntRt(BigDecimal rate, RatePeriod ratePeriod, BigDecimal floatRate) {
		return rate.multiply(floatRate).divide(BigDecimal.valueOf(ratePeriod.getSmall()), CALC_SCALE, ROUNDING_MODE);
//		return rate.multiply(floatRate).divide(BigDecimal.valueOf(ratePeriod.getSmall()), MathContext.DECIMAL64).setScale(MID_SCALE, ROUNDING_MODE);
	}
	
	/**
	 * 计算日利率
	 * 从loan到term的利率计算, 不考虑客户浮动利率
	 * @param rate
	 * @param ratePeriod
	 * @return
	 */
	public static BigDecimal calcDayIntRt(BigDecimal rate, RatePeriod ratePeriod) {
		return rate.divide(BigDecimal.valueOf(ratePeriod.getSmall()), CALC_SCALE, ROUNDING_MODE);
//		return rate.divide(BigDecimal.valueOf(ratePeriod.getSmall()), MathContext.DECIMAL64).setScale(MID_SCALE, ROUNDING_MODE);
	}
	
	/**
	 * 计算月利率
	 * 从loan到term的利率计算, 处理客户浮动利率
	 * 月利率 = 日利率*大月数
	 * 月利率 = 年利率/12
	 * @param rate
	 * @param ratePeriod
	 * @param floatRate
	 * @return
	 */
	public static BigDecimal calcMonthIntRt(BigDecimal rate, RatePeriod ratePeriod, BigDecimal floatRate) {
		BigDecimal baseRate = BigDecimal.ZERO;
		switch (ratePeriod) {
		case M:
			baseRate = rate.multiply(floatRate);
			break;
		case D:
			baseRate = rate.multiply(floatRate).multiply(BigDecimal.valueOf(RatePeriod.M.getSmall()));
			break;
		case Y:
			baseRate = rate.multiply(floatRate).divide(BigDecimal.valueOf(YEAR_MONTH), CALC_SCALE, ROUNDING_MODE);
//			baseRate = rate.multiply(floatRate).divide(BigDecimal.valueOf(YEAR_MONTH), MathContext.DECIMAL64);
			break;	
		default:
			throw new IllegalArgumentException(RATE_PERIOD_ERROR + ratePeriod);
		}
		return baseRate.setScale(MID_SCALE, ROUNDING_MODE);
	}
	
	/**
	 * 计算月利率
	 * 从loan到term的利率计算, 不考虑客户浮动利率
	 * 月利率 = 日利率*大月数
	 * 月利率 = 年利率/12
	 * @param rate
	 * @param ratePeriod
	 * @return
	 */
	public static BigDecimal calcMonthIntRt(BigDecimal rate, RatePeriod ratePeriod) {
		BigDecimal baseRate = BigDecimal.ZERO;
		switch (ratePeriod) {
		case M:
			baseRate = rate;
			break;
		case D:
			baseRate = rate.multiply(BigDecimal.valueOf(RatePeriod.M.getSmall()));
			break;
		case Y:
			baseRate = rate.divide(BigDecimal.valueOf(YEAR_MONTH), CALC_SCALE, ROUNDING_MODE);
//			baseRate = rate.divide(BigDecimal.valueOf(YEAR_MONTH), MathContext.DECIMAL64);
			break;
		default:
			throw new IllegalArgumentException(RATE_PERIOD_ERROR + ratePeriod);
		}
		return baseRate.setScale(MID_SCALE, ROUNDING_MODE);
	}
	
	/**
	 * 计算年利率, 不考虑客户浮动利率
	 * @param rate
	 * @param ratePeriod
	 * 年利率 = 日利率*大年数
	 * 年利率 = 月利率*12
	 * @return
	 */
	public static BigDecimal calcYearIntRt(BigDecimal rate, RatePeriod ratePeriod) {
		BigDecimal baseRate = BigDecimal.ZERO;
		switch (ratePeriod) {
		case M:
			baseRate = rate.multiply(BigDecimal.valueOf(YEAR_MONTH));
			break;
		case D:
			baseRate = rate.multiply(BigDecimal.valueOf(RatePeriod.Y.getSmall()));
			break;
		case Y:
			baseRate = rate;
			break;
		default:
			throw new IllegalArgumentException(RATE_PERIOD_ERROR + ratePeriod);
		}
		return baseRate.setScale(MID_SCALE, ROUNDING_MODE);
	}
	
	/**
	 * 计算a * x + b，返回指定精度数据
	 * @param a
	 * @param x
	 * @param b
	 * @param scale
	 * @return a * x + b
	 */
	public static BigDecimal calcAXPlusB(BigDecimal a, BigDecimal x, BigDecimal b, int scale){
		return a.multiply(x).add(b).setScale(scale, ROUNDING_MODE);
	}
	
	/**
	 * 计算余额成分金额, 宽限日判断
	 * 
	 * @param isBatch
	 * @param graceDate
	 * @param processDate
	 * @param baseAmt 当期／合计金额
	 * @param acruAmt
	 * @return
	 */
	public static BigDecimal calcGraceAmt(boolean isBatch, Date graceDate, Date processDate, BigDecimal baseAmt, BigDecimal acruAmt) {
		if(isBatch) processDate = KC.date.addDays(processDate, 1);
		if(KC.date.truncatedCompareTo(processDate, graceDate, Calendar.DATE) >0){
			return baseAmt.add(acruAmt.setScale(RESULT_SCALE, ROUNDING_MODE));
		}else{
			return baseAmt;
		}
	}
	
	
	/**
	 * 累加累计金额, 宽限日判断
	 * 
	 * @param graceDate
	 * @param processDate
	 * @param amt
	 * @param acruAmt
	 * @return
	 */
	public static BigDecimal appendGraceAcru(Date graceDate, Date processDate, BigDecimal amt, BigDecimal acruAmt) {
		if(KC.date.truncatedCompareTo(processDate, graceDate, Calendar.DATE) >=0){
			return amt.add(acruAmt.setScale(RESULT_SCALE, ROUNDING_MODE));
		}else{
			return amt;
		}
	}
	
	
	/**
	 * 计算增量累计金额
	 * 
	 * @param baseAmt
	 * @param rate
	 * @param days
	 * @return
	 */
	public static BigDecimal calcAcruAmt(BigDecimal baseAmt, BigDecimal rate, Integer days) {
		return (baseAmt.multiply(rate).multiply(BigDecimal.valueOf(days))).setScale(RESULT_SCALE_ZERO, ROUNDING_MODE);
	}
	

	/**
	 * 计算容差金额
	 * 
	 * @param qualGraceBal
	 * @param overDueTolerRate
	 * @param overDueTolerAmt
	 * @return
	 */
	public static BigDecimal calcTolerAmt(BigDecimal qualGraceBal, BigDecimal overDueTolerRate, BigDecimal overDueTolerAmt){
		return qualGraceBal.multiply(overDueTolerRate).add(overDueTolerAmt).setScale(RESULT_SCALE, ROUNDING_MODE);
	}
	
	/**
	 * 计算费用
	 * @param baseAmt
	 * @param rate
	 * @param fixAmt
	 * @return
	 */
	public static BigDecimal calcFeeAmt(BigDecimal baseAmt, BigDecimal rate, BigDecimal fixAmt){
		return baseAmt.multiply(rate).add(fixAmt).setScale(RESULT_SCALE, ROUNDING_MODE);
	}
	
//	public static void main(String[] args) {
//		BigDecimal three = BigDecimal.valueOf(3);
//		
//		System.out.println(BigDecimal.ONE.divide(three, 20, ROUNDING_MODE));
//		System.out.println(BigDecimal.ONE.divide(three, MathContext.DECIMAL64));
//		// 1除以3乘以3等于1? 逗我呢?
//		System.out.println(BigDecimal.ONE.divide(three, 20, ROUNDING_MODE).multiply(three).setScale(Constants.RESULT_SCALE, ROUNDING_MODE));
//		System.out.println(BigDecimal.ONE.divide(three, MathContext.DECIMAL64).multiply(three, MathContext.DECIMAL32));
//		System.out.println(BigDecimal.ONE.divide(three, 20, ROUNDING_MODE).multiply(three).setScale(Constants.CALC_SCALE, ROUNDING_MODE));
//		System.out.println(BigDecimal.ONE.divide(three, MathContext.DECIMAL64).multiply(three, MathContext.DECIMAL64));
//	}

	public static BigDecimal calcRate(CycleType cycleType, RatePeriod ratePeriod, BigDecimal rate) {
		switch (cycleType) {
		case D: return calcDayIntRt(rate, ratePeriod);
		case M: return calcMonthIntRt(rate, ratePeriod);
		case Y: return calcYearIntRt(rate, ratePeriod);
		default: RespCode.E_002.exception("未知的周期类型" + cycleType);;
		}
		return null;
	}
	/**
	 * 计算增量累计金额
	 * 
	 * @param baseAmt
	 * @param rate
	 * @param days
	 * @param keepPrecision
	 * @return
	 */
	public static BigDecimal calcAcruAmtByProductPrecision(BigDecimal baseAmt, BigDecimal rate, Integer days,int keepPrecision ) {
		return (baseAmt.multiply(rate).multiply(BigDecimal.valueOf(days))).setScale(keepPrecision, ROUNDING_MODE);
	}

}
