package cn.caijiajia.repayfront.util;

import com.google.common.base.Preconditions;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.util.Calendar;
import java.util.Date;

/**
 * Created by zengxiaojie on 2019/07/03.
 */
public class DateUtil {

    private static final String FORMATE_DATE = "yyyy-MM-dd";
    private static final String FORMATE_SECONDS = "HH:mm:ss";
    public static final String FULL_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 当前日期 + 一定天数
     *
     * @param days
     * @return
     */
    public static Date addDays(int days) {
        return DateTime.now().plusDays(days).toDate();
    }

    /**
     * 传入日期 + 一定天数
     *
     * @param days
     * @return
     */
    public static Date addDays(Date date, int days) {
        DateTime dateTime = new DateTime(date);
        return dateTime.plusDays(days).toDate();
    }

    //返回的时间是当天0点,并不是前一天23点59分59秒
    public static Date getStartDateTimeOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay().toDate();
    }

    /**
     * 计算俩者相差天数，精确到秒
     * date2 - date1
     * @param date1
     * @param date2
     * @return
     */
    public static int daysBetween(Date date1, Date date2) {
        return Days.daysBetween(new DateTime(date1), new DateTime(date2)).getDays();
    }

    public static Date parseToDate(String dateTimeStr, String formatStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormat.forPattern(formatStr);
        DateTime dateTime = dateTimeFormatter.parseDateTime(dateTimeStr);
        return dateTime.toDate();
    }


    public static Date parseToDate(String dateTimeStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormat.forPattern(FORMATE_DATE);
        DateTime dateTime = dateTimeFormatter.parseDateTime(dateTimeStr);
        return dateTime.toDate();
    }

    public static String formatDate(DateTime dateTime, String patten) {
        return dateTime.toString(patten);
    }

    /**
     * 判断当前时间是否在时间范围内，只比较时分秒
     *
     * @param startTime 时分秒格式 HH:mm:ss
     * @param endTime   时分秒格式 HH:mm:ss
     * @return
     */
    public static boolean isInHour(Date date, String startTime, String endTime) {
        String oneDayStartTime = "00:00:00";
        String oneDayEndTime = "23:59:59";
        // 先判断开始时间 和 结束时间是否是同一天
        if (startTime.indexOf(":") < 0 || endTime.indexOf(":") < 0) {
            return true;
        } else {
            String currentTime = DateUtil.formatDate(new DateTime(date), DateUtil.FORMATE_SECONDS);
            // 如果结束时间 小于 开始时间，说明跨日
            if (compareTime(endTime, startTime) < 0) {
                // 跨日需要拆分两个时间段，判断当前时间大于等于开始时间 且 小于等于23：59：59
                if (compareTime(currentTime, startTime) > -1 && compareTime(currentTime, oneDayEndTime) < 1) {
                    return true;
                } else {
                    if (compareTime(currentTime, oneDayStartTime) > -1 && compareTime(currentTime, endTime) < 1) {
                        return true;
                    }
                }
            }

            return compareTime(currentTime, startTime) > -1 && compareTime(currentTime, endTime) < 1;
        }
    }

    /**
     * 判断当前时间是否在日期范围内，比较年月日时分秒
     *
     * @param date
     * @param startTimeStr
     * @param endTimeStr
     * @return
     */
    public static boolean isInDate(Date date, String startTimeStr, String endTimeStr) {
        Date startDate = DateUtil.parseToDate(startTimeStr, DateUtil.FULL_FORMAT);
        Date endDate = DateUtil.parseToDate(endTimeStr, DateUtil.FULL_FORMAT);

        return date.getTime() >= startDate.getTime() && date.getTime() <= endDate.getTime();
    }

    /**
     * 结束时间 是否 早于开始时间
     *
     * @param startTime
     * @param endTime
     * @return
     */
    private static int compareTime(String startTime, String endTime) {
        String[] startTimeArr = startTime.split(":");
        int startSeconds = Integer.valueOf(startTimeArr[0]) * 3600 + Integer.valueOf(startTimeArr[1]) * 60 + Integer.valueOf(startTimeArr[2]);
        String[] endTimeArr = endTime.split(":");
        int endSeconds = Integer.valueOf(endTimeArr[0]) * 3600 + Integer.valueOf(endTimeArr[1]) * 60 + Integer.valueOf(endTimeArr[2]);

        return (startSeconds < endSeconds) ? -1 : ((startSeconds == endSeconds) ? 0 : 1);
    }

    public static Date getNowDate() {
        return new Date();
    }

    /**
     * 对指定时间添加月数
     * @param currDate 指定时间
     * @param monthNum 月数
     * @return 添加后的时间
     */
    public static Date addMonth(Date currDate,int monthNum){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currDate);
        calendar.add(Calendar.MONTH,monthNum);
        return calendar.getTime();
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
}
