package cn.caijiajia.paymentengine.util;

import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * @author wuxiaoxing
 * @description
 * @create 2019-01-02 下午5:46
 */
public class DateUtil {
    public static final String PATTERN_ALL = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_YEAR_MONTH_DAY = "yyyy-MM-dd";
    public static final String PATTERN_YEAR_MONTH_DAY_HOUR_MINUTE = "yyyy-MM-dd HH:mm";
    public static final String PATTERN_ALL_ONE = "yyyyMMddHHmmss";
    public static final String PATTERN_ALL_WITH_ZONE = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    public static Date getNowDate(){
        return  new Date();
    }

    public static String getNowDateByFormat(String pattern){
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        return formatter.format(new Date());
    }
    /**
     * 转换时间 String 转 Date
     *
     * @param str
     * @return
     */
    public static Date convertStrToDate(String str, String pattern) {
        if (str == null || "".equals(str)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        try {
            return sdf.parse(str);
        } catch (ParseException e) {
            return null;
        }
    }

    public static Date parseStr2Date(String dateStr) {
        if (StringUtils.isEmpty(dateStr)) {
            return null;
        }
        String pattern = PATTERN_ALL;
        if (dateStr.contains("T")) {
            pattern = PATTERN_ALL_WITH_ZONE;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        try {
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }

    }

    /**
     * 转换时间 Date 转 String
     *
     * @param date
     * @return
     */
    public static String convertDateToStr(Date date, String format) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(date);
    }


    /**
     * 日期比较相差天数
     *
     * @param date1 date2
     * @return
     */
    public static int differ(Date date1, Date date2) {
        Preconditions.checkNotNull(date1);
        Preconditions.checkNotNull(date2);
        Calendar aCalendar = Calendar.getInstance();
        aCalendar.setTime(convertStrToDate(convertDateToStr(date1, PATTERN_YEAR_MONTH_DAY), PATTERN_YEAR_MONTH_DAY));
        long day1 = aCalendar.getTime().getTime();
        aCalendar.setTime(convertStrToDate(convertDateToStr(date2, PATTERN_YEAR_MONTH_DAY), PATTERN_YEAR_MONTH_DAY));
        long day2 = aCalendar.getTime().getTime();
        return (int) Math.abs((day1 - day2) / (1000 * 60 * 60 * 24));
    }

    /**
     * 获取前几天日期String yyyy-MM-dd
     *
     * @return
     * @Param
     */
    public static String getBeforeDateStr(Integer days) {
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        date = calendar.getTime();
        return convertDateToStr(date, PATTERN_YEAR_MONTH_DAY);
    }

    /**
     * 获取前几天日期
     */
    public static Date getBeforeDateTime(Integer days) {
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, -days);
        date = calendar.getTime();
        return date;
    }

    /**
     * 比较日期是否小于或等于日期
     *
     * @return
     * @Param
     */
    public static boolean compareIsBeforeOrEqual(Date date1, Date date2) {
        Preconditions.checkNotNull(date1);
        Preconditions.checkNotNull(date2);
        Calendar aCalendar = Calendar.getInstance();
        aCalendar.setTime(date1);
        long day1 = aCalendar.getTime().getTime();
        aCalendar.setTime(date2);
        long day2 = aCalendar.getTime().getTime();
        if (day1 - day2 <= 0) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 获取日期中最大时间点
     *
     * @return
     * @Param
     */
    public static Date getMaxOfDate(Date date) {
        return convertStrToDate(convertDateToStr(date, PATTERN_YEAR_MONTH_DAY) + " 23:59:59", PATTERN_ALL);
    }

    /**
     * 计算两个日期相差时间（单位 S ）
     *
     * @return
     * @Param
     */
    public static Integer calcDateDifferSeconds(Date date1, Date date2) {
        Preconditions.checkNotNull(date1);
        Preconditions.checkNotNull(date2);
        Calendar aCalendar = Calendar.getInstance();
        aCalendar.setTime(date1);
        long day1 = aCalendar.getTime().getTime();
        aCalendar.setTime(date2);
        long day2 = aCalendar.getTime().getTime();
        return (int) Math.abs((day1 - day2) / 1000);
    }

    /**
     * 日期比较相差分钟
     * 返回  =  date2 - date1
     * @param date1 date2
     * @return
     */
    public static long differMinutes(Date date1, Date date2) {
        Preconditions.checkNotNull(date1);
        Preconditions.checkNotNull(date2);
        Calendar aCalendar = Calendar.getInstance();
        aCalendar.setTime(date1);
        long day1 = aCalendar.getTime().getTime();
        aCalendar.setTime(date2);
        long day2 = aCalendar.getTime().getTime();
        return (day2 - day1) / (1000 * 60);
    }
    /**
     * 将一个日期型转换为'yyyy-MM-dd HH:mm:ss'格式字串
     *
     * @param aDate
     * @return
     */
    public static String toLongDateString(Date aDate) {
        return convertDateToStr(aDate, PATTERN_ALL);
    }

//    public static void main(String[] args) {
//        System.out.println(getBeforeDateTimeStr(1));
//    }
}
