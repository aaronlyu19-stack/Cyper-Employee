package cn.caijiajia.lendengine.lendfront.util;


import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class LFUtils {

	/**
	 * 获取当前日期是星期几<br>
	 *
	 * @param
	 * @return 当前日期是星期几
	 */
	public static Integer getWeekOfDate() {
		LocalDate localDate = LocalDate.now();
		DayOfWeek dayOfWeek = localDate.getDayOfWeek();
		return dayOfWeek.getValue();
	}

	public static Integer toFen(BigDecimal yuan) {
		if (yuan == null)
			return 0;
		return yuan.multiply(new BigDecimal(100)).intValue();
	}
}
