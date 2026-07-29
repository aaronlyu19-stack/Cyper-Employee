package cn.caijiajia.payment.util;

import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

/**
 * 日期处理的共通方法
 */
public class DateUtil {
	public static final String ALL = "yyyy-MM-dd HH:mm:ss";

	public static final String PATTERN = "yyyyMMddHHmmss";
	public static final String DATA_FORMAT_YMD = "yyyyMMdd";
	public static final String DATA_FORMAT_Y_M_D = "yyyy-MM-dd";

    /**
     * statement:获取当天日期时间
     *
     * @param pattern 日期格式
     * @return 当天日期时间
     */
    public static String getNow(String pattern) {
        return dateToString(new Date(), pattern);
    }
    /**
     * statement:获取当天日期时间
     * 默认格式yyyyMMddHHmmss
     * @return 当天日期时间
     */
    public static String getDefaultNow() {
        return dateToString(new Date(), PATTERN);
    }

    /**
     * 日期转为字符串,默认转换后的字符串格式为yyyy-MM-dd
     *
     * @param date    日期
     * @param pattern 转换格式
     * @return 转换后的字符串
     */
    public static String dateToString(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        if (StringUtil.isNullOrWhiteSpace(pattern)) {
            pattern = "yyyy-MM-dd";
        }
        SimpleDateFormat format = new SimpleDateFormat(pattern);
        return format.format(date);
    }

    /**
     * 字符串转为日期,默认字符串格式为yyyy-MM-dd
     *
     * @param dateStr 日期字符串
     * @param pattern 转换格式
     * @return 转换后的日期或null(转换失败)
     */
    public static Date stringToDate(String dateStr, String pattern) {
        if (StringUtil.isNullOrWhiteSpace(dateStr)) {
            return null;
        }
        if (StringUtil.isNullOrWhiteSpace(pattern)) {
            pattern = "yyyy-MM-dd";
        }
        SimpleDateFormat format = new SimpleDateFormat(pattern);
        try {
            return format.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获得当时的日期
     *
     * @return 当时的日期
     */
    public static Date getNow() {
        Calendar cal = Calendar.getInstance();
        return cal.getTime();
    }

    /**
     * 获得前一天的日期
     *
     * @return 前一天的日期
     */
    public static Date getYesterday() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        return cal.getTime();
    }

    /**
     * n为正整数时：后N天
     * n为负整数时：前天
     *
     * @return
     */
    public static Date getOtherDay(int n) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, n);
        return cal.getTime();
    }

    /**
     * 根据当天日期，取得指定天数之前（之后）的日期
     *
     * @param diff 距离当天的天数（正数为当天之后，负数为当天之前）
     * @return 指定的日期
     */
    public static Date getSpecifiedDate(int diff) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, diff);
        return cal.getTime();
    }

    /**
     * 根据当时日期，取得指定时间之前（之后）的日期
     *
     * @param diffDate 距离当时的天数（正数为当天之后，负数为当天之前）
     * @param diffHour 距离当时的小时数（正数为当天之后，负数为当天之前
     * @param diffMinute 距离当时的分钟数（正数为当天之后，负数为当天之前
     * @param diffSecond 距离当时的秒数（正数为当天之后，负数为当天之前
     * @return 指定的日期
     */
    public static Date getSpecifiedDate(int diffDate,int diffHour,int diffMinute,int diffSecond) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, diffDate);
        cal.add(Calendar.HOUR, diffHour);
        cal.add(Calendar.MINUTE, diffMinute);
        cal.add(Calendar.SECOND, diffSecond);
        return cal.getTime();
    }

    /**
     * 根据指定日期，取得指定天数之前（之后）的日期
     *
     * @param diff 距离指定日期的天数（正数为指定日期之后，负数为指定日期之前）
     * @return 指定的日期
     */
    public static Date getSpecifiedDate(Date date, int diff) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, diff);
        return cal.getTime();
    }

    /**
     * 根据指定日期，取得指定天数之前（之后）的日期（字符串）
     *
     * @param date yyyy-mm-dd
     * @param diff 距离指定日期的天数（正数为指定日期之后，负数为指定日期之前）
     * @return 指定的日期(yyyy-mm-dd)
     */
    public static String getSpecifiedDateString(String date, int diff) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(stringToDate(date, ""));
        cal.add(Calendar.DATE, diff);
        return dateToString(cal.getTime(), "");
    }

    /**
     * 字符串转为日期,默认字符串格式为yyyy-MM-dd
     *
     * @param dateStr 日期字符串
     * @return 转换后的日期或null(转换失败)
     */
    public static Date stringToDate(String dateStr) {
        if (StringUtil.isNullOrWhiteSpace(dateStr)) {
            return null;
        }
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat format = new SimpleDateFormat(pattern);
        try {
            return format.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    public static String getStringDate() {
        Date currentTime = new Date();
        SimpleDateFormat formatter1 = new SimpleDateFormat("yyyyMMdd");
        SimpleDateFormat formatter2 = new SimpleDateFormat("HHmmss");
        String dateString = formatter1.format(currentTime)+"T"+formatter2.format(currentTime);
        return dateString;
    }

    /**
     * 时间加减 单位小时
     * @param diff
     * @return
     */
    public static Date addAndSubtractHour(int diff) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR_OF_DAY, diff);
        return cal.getTime();
    }

    /**
     * 时间加减 单位分
     * @param diff
     * @return
     */
    public static Date addAndSubtractMin(int diff) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MINUTE, diff);
        return cal.getTime();
    }

    public static Date getEndTimeOfDay(Date date) {
        return new DateTime(date).withHourOfDay(23).withMinuteOfHour(59).withSecondOfMinute(59).toDate();
    }

    public static Date getStartTimeOfDay(Date date) {
        return new DateTime(date).withHourOfDay(0).withMinuteOfHour(0).withSecondOfMinute(0).toDate();
    }

    /**
     * 计算两个日期之间的天数差（忽略时间部分）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 天数差（endDate - startDate），若任一日期为null则抛出IllegalArgumentException
     */
    public static int daysBetween(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("日期参数不能为null");
        }

        // 截断时间部分，仅保留日期信息
        Date start = DateUtils.truncate(startDate, Calendar.DATE);
        Date end = DateUtils.truncate(endDate, Calendar.DATE);

        // 计算毫秒差并转换为天数
        long diffMillis = end.getTime() - start.getTime();
        return (int) (diffMillis / (1000L * 60 * 60 * 24));
    }

    /** *
     * 格式化日期时间
     * @param dateStr 要格式化的日期时间字符串
     * @param oldPattern 原日期时间格式
     * @param newPattern 目标日期时间格式
     * @return 格式化后的日期时间字符串
     */
    public static String formatDateTime(String dateStr, String oldPattern, String newPattern) {
        // 定义输入格式和输出格式
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern(oldPattern);
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern(newPattern);

        // 解析并转换格式
        LocalDateTime dateTime = LocalDateTime.parse(dateStr, inputFormatter);
        return dateTime.format(outputFormatter);
    }
}
