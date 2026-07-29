package cn.sunline.cls.own.facility.util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DateRangePickerTransfer {
	
	/**
	 * daterangepicker日期的转换类 返回两个日期
	 * @author chenpengyu 13526652680
	 * 2017年3月2日 下午5:17:30
	 * @param pickerTime 前端传的日期
	 * @return 一个startDate 一个endDate
	 */
	public static List<Date> transDate(String pickerTime) {
		Calendar c = Calendar.getInstance();
		List<Date> resList = new ArrayList<Date>();
		
		c.set(Integer.parseInt(pickerTime.substring(6, 10)), Integer.parseInt(pickerTime.substring(0, 2))-1, Integer.parseInt(pickerTime.substring(3, 5)), 0, 0, 0);
		Date startDate = new Date();
		startDate = c.getTime();
		
		c.set(Integer.parseInt(pickerTime.substring(19, 23)), Integer.parseInt(pickerTime.substring(13, 15))-1, Integer.parseInt(pickerTime.substring(16, 18)), 23, 59, 59);
		Date endDate = new Date();
		endDate = c.getTime();
		
		resList.add(startDate);
		resList.add(endDate);
		
		return resList;
	}
	
	
}
