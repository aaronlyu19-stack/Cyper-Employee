package cn.sunline.cls.base.facility.util;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.CycleAdjType;
import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.KC;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.*;
import java.util.Date;

/**
 * loan的日期计算
 * 
 * @author yuyang
 */
@Component
public class DateUtils {
	
	private static final String CYCLE_TYPE_ERROR = "周期类型异常: ";
	private static final String CYCLE_ADJ_TYPE_ERROR = "结息日月末调整类型异常: ";
	public static final String YYYYMMDD = "yyyyMMdd";
	public static final String YYMMDD = "yyMMdd";
	public static final String HHMMSS = "HHmmss";
	public static final String YYYYMM = "yyyyMM";
	public static final String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
	public static final String YYYY = "yyyy";
	public static final String MM = "MM";
	public static final String DD = "dd";
	public static final String YYYYMMDDSLASH = "yyyy/MM/dd";
	public static final String YYYYMMDDHHMMSSNOMARK = "yyyyMMddHHmmss";
	public static final String YYYYMMDDWITHWORD = "yyyy年MM月dd日";
	public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
	
	/**
	 * 获取首个结息日
	 * 
	 * @param withdrawDate
	 * @param product
	 * @return
	 */
	public static Date getFirstCycleDate(Date withdrawDate, Product product, RepayMethod repayMethod, Integer cycleInterval){
		DateTime cycleDate = getCycleDate(withdrawDate, repayMethod, product.cycleTypeMap.get(repayMethod), cycleInterval);
		
		if(cycleDate.getDayOfMonth() <=28){
			return cycleDate.toDate();
		}
		
		return fixCycleDate(product,repayMethod,cycleDate.toDate());
		
	}
	
	/**
	 * 获取下个结息日期
	 * 
	 * @param lastCycleDate
	 * @param product
	 * @return
	 */
	public static Date getNextCycleDate(Date lastCycleDate, Product product, RepayMethod repayMethod, Integer cycleInterval){
		DateTime cycleDate = getCycleDate(lastCycleDate, repayMethod, product.cycleTypeMap.get(repayMethod), cycleInterval);
		
		if(cycleDate.getDayOfMonth() <=28){
			return cycleDate.toDate();
		}
		return fixCycleDate(product,repayMethod,cycleDate.toDate());
	}
	
	
	public static Date fixCycleDate(Product product, RepayMethod repayMethod, Date cycleDate){
		CycleAdjType cycleAdjType = product.cycleAdjTypeMap.get(repayMethod);
		Integer cycleAdjValue = product.cycleAdjValueMap.get(repayMethod);
		return fixCycleDate(cycleAdjType, cycleAdjValue, cycleDate);
	}
	
	public static Date fixCycleDate(CycleAdjType cycleAdjType, Integer cycleAdjValue, Date cycleDate){
		DateTime cycleDateTime = new DateTime(cycleDate);
		if (cycleAdjType != null) {
			switch (cycleAdjType) {
			case T:
				break;
			case A:
				cycleDateTime = cycleDateTime.minusDays(cycleAdjValue);
				break;
			case D:
				cycleDateTime = cycleDateTime.plusDays(cycleAdjValue);
				break;
			case S:
				cycleDateTime = cycleDateTime.dayOfMonth().setCopy(cycleAdjValue);
				break;
			case N:
				cycleDateTime = cycleDateTime.plusMonths(1).dayOfMonth().setCopy(cycleAdjValue);
				break;
			default:
				throw new IllegalArgumentException(CYCLE_ADJ_TYPE_ERROR +cycleAdjType);
			}
		}
		return cycleDateTime.toDate();
	}
	
	
	/**
	 * 通过周期类型+间隔获取结息日
	 * 
	 * @param cycleDate
	 * @param product
	 * @return
	 */
	public static DateTime getCycleDate(Date cycleDate, RepayMethod repayMethod, CycleType cycleType, Integer cycleInterval) {
		if(repayMethod==RepayMethod.AT){
			switch (cycleType) {
			case D:
				return new DateTime(cycleDate).plusDays(1);
			case M:
			case A:
				return new DateTime(cycleDate).plusMonths(1);
			default:
				throw new IllegalArgumentException(CYCLE_TYPE_ERROR + cycleType);
			}
		}else{
			switch (cycleType) {
			case D:
				return new DateTime(cycleDate).plusDays(cycleInterval);
			case M:
			case A:
				return new DateTime(cycleDate).plusMonths(cycleInterval);
			default:
				throw new IllegalArgumentException(CYCLE_TYPE_ERROR + cycleType);
			}
		}
	}
	
	
	/**
	 * 获取逾期天数
	 * 
	 * @param overDueDate
	 * @param processDate
	 * @param isBatch
	 * @return
	 */
	public static Integer getOverDueDays(Date overDueDate, Date processDate, boolean isBatch){
		if(overDueDate==null){
			return 0;
		}
		Integer overDueDays = KC.date.daysBetween(overDueDate, processDate);
		if(isBatch){
			overDueDays = overDueDays +1;
		}
		return overDueDays;
	}

	/**
	 * 判断date1是否在date2之前
	 * @param date1
	 * @param date2
	 * @return date1在date2之前返回true，否则返回false
	 */
	public static Boolean compareDate(Date date1,Date date2){
		if(date1.getTime() > date2.getTime()){
			return true;
		}
		return false;
	}

	/**
	 * 判断date1，date2，date3的时间比较
	 * @param date1 当前时间
	 * @param date2
	 * @param date3
	 * @return  返回1，date1在date2之后，返回2，date1 在date2和date3之间，返回3，date1在date3之前
	 */
	public static Integer compareDate(Date date1,Date date2,Date date3){
		long time1 = date1.getTime();
		long time2 = date2.getTime();
		long time3 = date3.getTime();
		if(time1 < time2){
			return 1;
		}else if(time1 > time3){
			return 3;
		}else {
			return 2;
		}
	}
	
	public static Date parse(String dateStr) {
		DateTimeFormatter format = DateTimeFormat.forPattern(YYYYMMDD);
		DateTime dateTime = DateTime.parse(dateStr, format);
		return dateTime.toDate();
	}

	/**
	 * 解析日期-按指定格式
	 *
	 * @param dateStr 日期字符串
	 * @param pattern 日期格式
	 * @return Date
	 */
	public static Date parse(String dateStr, String pattern) {
		DateTimeFormatter format = DateTimeFormat.forPattern(pattern);
		DateTime dateTime = DateTime.parse(dateStr, format);
		return dateTime.toDate();
	}
	
	/**
	 * 格式化日期
	 * @param date
	 * @param pattern
	 * @return
	 */
	public static String format(Date date, String pattern) {
		if (date == null) {
			return null;
		} else {
			SimpleDateFormat sdf = new SimpleDateFormat(pattern);
			return sdf.format(date);
		}
	}
	
	/**
	 * 格式化日期int
	 * @param date
	 * @param pattern
	 * @return
	 */
	public static int formatToInt(Date date, String pattern) {
		if (date == null) {
			return 20991231;
		} else {
			SimpleDateFormat sdf = new SimpleDateFormat(pattern);
			return Integer.parseInt(sdf.format(date));
		}
	}

	/**
	 * 获取当天的零点时间
	 *
	 * @return 返回当天零点的时间戳，格式为Date类型
	 */
	public static Date getStartOfToday() {
		LocalDateTime localDateTime = LocalDate.now().atStartOfDay();
		return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
	}

	/**
	 * 获取给定日期当天的零点时间。
	 * 该方法将传入的日期时间转换为当天的零点时间，即从午夜开始的时间。
	 *
	 * @param date 传入的日期，可以是任意时间点。
	 * @return 返回当天零点的 Date 对象。
	 */
	public static Date getStartOfToday(Date date) {
		LocalDateTime localDateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
		ZonedDateTime zdt = localDateTime.toLocalDate().atStartOfDay(ZoneId.systemDefault());
		return Date.from(zdt.toInstant());
	}

	/**
	 * 获取当天的末尾时间
	 *
	 * @return
	 */
	public static Date getEndOfToday() {
		LocalDateTime localDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
		return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
	}

	/**
	 * 两个日期比较,判断d1是否在d2之后
	 * @param d1 比较值
	 * @param d2 目标值
	 * @return
	 */
	public static boolean after(Date d1,Date d2) {
		if (d1 == null) {
			return false;
		}
		if (d2 == null) {
			return true;
		}
		return d1.compareTo(d2) > 0;
	}

}
