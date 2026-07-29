package cn.caijiajia.payment.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by lvwj
 */
public class AccountSummaryUtil {
	private static final DateFormat FORMATTER = new SimpleDateFormat("yyyy-MM-dd");
	
	/**
	 * statement：两个日期中间的日期列表
	 * 
	 * @param： 
	 * @throws ParseException 
	 * @return：
	 */
	public static List<String> subDay(String fromDay, String toDay) throws ParseException {
		List<String> paramList = new ArrayList<String>();
		Calendar startDay = Calendar.getInstance();
		Calendar endDay = Calendar.getInstance();
		
		//如果开始日期为空，返回空对象
		if ("".equals(fromDay)) {
			return paramList;
		}
		
		startDay.setTime(FORMATTER.parse(fromDay));
		if ("".equals(toDay)) {
			//设置结束日期为系统日期
			endDay.setTime(FORMATTER.parse(getNow("")));	
		} else {
			endDay.setTime(FORMATTER.parse(toDay));	
		}
		
		// 给出的日期开始日比终了日大则不执行打印
		if (startDay.compareTo(endDay) > 0) {
			return paramList;
		} 
		else if (startDay.compareTo(endDay) == 0) {
			paramList.add(FORMATTER.format(startDay.getTime()));
			return paramList;
		}
		else {
			// 现在打印中的日期
			Calendar currentPrintDay = startDay;
			while (true) {
				paramList.add(FORMATTER.format(currentPrintDay.getTime()));
				// 日期加一
				currentPrintDay.add(Calendar.DATE, 1);
				// 日期加一后判断是否达到终了日
				if (currentPrintDay.compareTo(endDay) == 0) {
					paramList.add(FORMATTER.format(currentPrintDay.getTime()));
					break;
				}
			}
		}
		return paramList;
	}
	
	/**
	 * statement:获取当天日期时间
	 * @param pattern 日期格式
	 * @return 当天日期时间
	 */
	public static String getNow(String pattern) {
		return dateToString(new Date(), pattern);
	}
	
	/**
	 * 日期转为字符串,默认转换后的字符串格式为yyyy-MM-dd
	 * 
	 * @param date 日期
	 * @param pattern  转换格式
	 * @return 转换后的字符串
	 */
	public static String dateToString(Date date, String pattern) {
		if (date == null) {
			return null;
		}
		if ("".equals(pattern)) {
			pattern = "yyyy-MM-dd";
		}
		SimpleDateFormat format = new SimpleDateFormat(pattern);
		return format.format(date);
	}
}
