package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.creditpay.common.constant.ErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateUnit;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.joda.time.Years;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

@Slf4j
public class DateUtil {

    public static final String ALL = "yyyyMMdd HH:mm:ss";
    public static final String ALL_2 = "yyyy-MM-dd HH:mm:ss";
    public static final String ALL_3 = "yyyyMMddHHmmss";
    public static final String NYR = "yyyy.MM.dd";
    public static final String NYR_1 = "yyyy-MM-dd";
    public static final String DATE_FORMAT_WITH_HYPHEN = "yyyy-MM-dd";
    public static final String DATE_FORMAT_WITH_NYRSFM = "yyyy-MM-dd HH:mm";
    public static final String DATE_FORMAT_WITH_YRSFM = "MM-dd HH:mm:ss";
    public static final String NYRSF = "yyyy.MM.dd HH:mm";
    public static final String NYRSFM = "yyyy.MM.dd HH:mm:ss";
    public static final String YR = "MM月dd号";
    public static final String MD = "MM月dd日";
    public static final String MMDD = "MM.dd";
    public static final String YYYYMM = "yyyyMM";
    public static final String YYYYMMDD = "yyyyMMdd";
    public static final String NYRSP = "yyyy/MM/dd";
    public static final String YMD = "yyyy年MM月dd日";
    public static final String YM = "yyyy年MM月";
    public static final String M = "MM月";


    public static int getAgeByBirthday(String idNo) throws ParseException {
        String strBirthDay = idNo.substring(12, idNo.length() - 4);
        DateTime birthday = new DateTime(new SimpleDateFormat(YYYYMMDD).parse(strBirthDay));
        return Years.yearsBetween(birthday, new DateTime()).getYears();
    }

    /**
     * 转换时间 yyyy-MM-dd 20160416
     *
     * @param str
     * @return
     */
    public static Date conver2Date(String str) {
        if (str == null || "".equals(str)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_WITH_HYPHEN);
        try {
            return sdf.parse(str);
        } catch (ParseException e) {
            return null;
        }
    }

    public static String convert2Str(Date date, String format) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(date);
    }

    /**
     * 转换时间 yyyy-MM-dd 20160416
     *
     * @param str
     * @return
     */
    public static Date convert2Date(String str, String sfm) {
        if (str == null || "".equals(str)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_WITH_HYPHEN);
        try {
            return convertTime(sdf.parse(str), sfm);
        } catch (ParseException e) {
            return null;
        }
    }

    public static Date String2Date(String dateStr, String sfm) {
        if (StringUtils.isEmpty(dateStr)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(sfm);
        try {
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    public static Date convertTime(Date date, String flag) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(date);
        if ("end".equals(flag)) {
            gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), gc.get(Calendar.DATE), 23, 59, 59);
        } else {
            gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), gc.get(Calendar.DATE), 0, 0, 0);
        }

        return gc.getTime();
    }

    public static Date getMockDate(Integer addDay, float ratio, String dateBase) {
        try {
            Date date = new Date();
            SimpleDateFormat sf = new SimpleDateFormat(DATE_FORMAT_WITH_HYPHEN);
            Date base = sf.parse(dateBase);
            long mockIncrease = (long) ((date.getTime() - base.getTime()) / ratio);
            Date now = new Date(base.getTime() + mockIncrease);
            if (addDay != null && addDay != 0) {
                now = new DateTime(now).plusDays(addDay).toDate();
            }
            return now;
        } catch (Exception e) {
            throw new CjjClientException(e);
        }
    }

    //返回的时间是当天0点,并不是前一天23点59分59秒
    public static DateTime getStartDateTimeOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay();
    }


    public static Date plusMonth(Date date, int month) {
        return new DateTime(date).plusMonths(month).toDate();
    }

    public static Date plusMinute(Date date, int minute) {
        return new DateTime(date).plusMinutes(minute).toDate();
    }

    public static Date plusDay(Date date, int day) {
        return new DateTime(date).plusDays(day).toDate();
    }

    public static Date plusHours(Date date, int hours) {
        return new DateTime(date).plusHours(hours).toDate();
    }

    /**
     * 日期字符串格式转换
     *
     * @param dateStr
     * @param format
     * @return
     */
    public static String formatDateStr(String dateStr, String format) {
        Date date = convert2Date(dateStr, "yyyyMMddHHmmSS");
        return convert2Str(date, format);
    }

    /**
     * 获取指定时间的当月最开始时间
     *
     * @param date
     * @return
     */
    public static Date getBeginMonth(Date date) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(date);
        gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), 1, 0, 0, 0);
        return gc.getTime();
    }

    public static int differentDaysByMillisecond(Date date1, Date date2) {
        int days = (int) ((date2.getTime() - date1.getTime()) / (1000 * 3600 * 24));
        return days;
    }


    /**
     * 获取指定时间下月最开始时间
     *
     * @param date
     * @return
     */
    public static Date getNextBeginMonth(Date date) {
        date = plusMonth(date, 1);
        return getBeginMonth(date);
    }

    /**
     * 获取日期的年和月
     *
     * @param date
     * @return
     */
    public static int[] getYearAndMonth(Date date) {
        int[] yearAndMonth = new int[2];
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        yearAndMonth[0] = calendar.get(Calendar.YEAR);
        yearAndMonth[1] = calendar.get(Calendar.MONTH) + 1;

        return yearAndMonth;
    }

    /**
     * 获取日期的年
     *
     * @param date
     * @return
     */
    public static String getYear(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return String.valueOf(calendar.get(Calendar.YEAR));
    }


    /**
     * 获取日期的月
     *
     * @param date
     * @return
     */
    public static String getMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return String.valueOf(calendar.get(Calendar.MONTH) + 1);
    }

    /**
     * 返回星期几
     *
     * @param date
     * @return
     */
    public static String getDayInWeek(Date date) {
        int dayInWeek = DateUtils.toCalendar(date).get(Calendar.DAY_OF_WEEK);
        String dayInWeekStr = "";
        switch (dayInWeek) {
            case Calendar.MONDAY:
                return "周一";
            case Calendar.TUESDAY:
                return "周二";
            case Calendar.WEDNESDAY:
                return "周三";
            case Calendar.THURSDAY:
                return "周四";
            case Calendar.FRIDAY:
                return "周五";
            case Calendar.SATURDAY:
                return "周六";
            case Calendar.SUNDAY:
                return "周日";
            default:
        }
        return dayInWeekStr;
    }


    /**
     * 比较两个日期相差的天数
     *
     * @param first  比较早的日期
     * @param second 比较晚的日期
     * @return
     */
    public static int getDiffDays(Date first, Date second) {
        Date firstDate = DateUtils.truncate(first, Calendar.DATE);
        Date secondDate = DateUtils.truncate(second, Calendar.DATE);
        return (int) ((secondDate.getTime() - firstDate.getTime()) / (1000 * 60 * 60 * 24));
    }


    /**
     * yyyyMMdd 转成 yyyy.MM.dd
     *
     * @param dateStr
     * @return
     */
    public static String dateStrFormart(String dateStr) {
        StringBuilder sb = new StringBuilder();
        sb.append(dateStr.substring(0, 4))
                .append(".")
                .append(dateStr.substring(4, 6))
                .append(".")
                .append(dateStr.substring(6, 8));
        return sb.toString();
    }

    public static DateTime getEndTimeOfDay(Date date) {
        return new DateTime(date).withHourOfDay(23).withMinuteOfHour(59).withSecondOfMinute(59);
    }

    /**
     * 获取当前日期是星期几<br>
     *
     * @param dt
     * @return 当前日期是星期几
     */
    public static String getWeekOfDate(Date dt) {
        String[] weekDays = {"7", "1", "2", "3", "4", "5", "6"};
        Calendar cal = Calendar.getInstance();
        cal.setTime(dt);

        int w = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (w < 0)
            w = 0;

        return weekDays[w];
    }


    /**
     * 判断是否为当天
     *
     * @param date 某个日期
     * @return true-是今天
     */
    public static boolean isNow(Date date) {
        // 默认的年月日的格式. yyyy-MM-dd
        // 当前时间
        Date now = new Date();
        SimpleDateFormat sf = new SimpleDateFormat(DATE_FORMAT_WITH_HYPHEN);
        //获取今天的日期
        String nowDay = sf.format(now);
        //对比的时间
        String day = sf.format(date);

        return day.equals(nowDay);
    }

    /**
     * 判断是否为当天
     *
     * @param date 某个日期
     * @param days 多少天之内
     * @return true-是今天
     */
    public static boolean isBetweenDays(Date date, int days) {
        // 默认的年月日的格式. yyyy-MM-dd
        // 当前时间
        Date now = cn.hutool.core.date.DateUtil.date();
        long betweenDay = cn.hutool.core.date.DateUtil.between(date, now, DateUnit.DAY);
        return betweenDay < days;
    }


    /**
     * 获取日期的DAY值
     *
     * @param date
     * @return
     */
    public static int getDayOfDate(Date date) {
        int d = 0;
        Calendar cd = Calendar.getInstance();
        cd.setTime(date);
        d = cd.get(Calendar.DAY_OF_MONTH);
        return d;
    }

    public static String getLastMonth(String date, Integer interval) {
        Calendar c = Calendar.getInstance();
        c.setTime(String2Date(date + "01", YYYYMMDD));
        c.add(Calendar.MONTH, interval);
        Date m = c.getTime();
        return convert2Str(m, YYYYMM);
    }

    public static int compareDate(String dateStr1, String dateStr2) {
        Date date1 = String2Date(dateStr1 + "01", YYYYMMDD);
        Date date2 = String2Date(dateStr2 + "01", YYYYMMDD);
        if (date1.getTime() > date2.getTime())
            return -1;
        else if (date1.getTime() < date2.getTime())
            return 1;
        else
            return 0;
    }

    public static Date plusDays(Date date, int day) {
        return (new DateTime(date).plusDays(day)).toDate();
    }

    public static Date addMonths(Date now, Integer interval) {
        if (now != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(now);
            calendar.add(2, interval);
            return calendar.getTime();
        } else {
            return null;
        }
    }

    /**
     * 获取月份最后一天
     *
     * @param date
     * @return
     */
    public static Date endDateOfMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        // 设置日期为本月最大日期
        calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DATE));
        return calendar.getTime();
    }

    /**
     * 比较两个日期相差的分钟数
     *
     * @param first  比较早的日期
     * @param second 比较晚的日期
     * @return
     */
    public static int getDiffDaysMinute(Date first, Date second) {
        return (int) ((second.getTime() - first.getTime()) / (1000 * 60));
    }


    /**
     * 比较两个日期相差的秒数
     *
     * @param first  比较早的日期
     * @param second 比较晚的日期
     * @return
     */
    public static int getDiffDaySend(Date first, Date second) {
        return (int) ((second.getTime() - first.getTime()) / 1000);
    }

    /**
     * 减 天
     *
     * @param date
     * @param day
     * @return
     */
    public static Date minusDay(Date date, int day) {
        return new DateTime(date).minusDays(day).toDate();
    }

    //判断选择的日期是否是本月
    public static boolean isThisMonth(Date time) {
        return isThisTime(time, "yyyy-MM");
    }

    private static boolean isThisTime(Date time, String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        String param = sdf.format(time);//参数时间
        String now = sdf.format(new Date());//当前时间
        if (param.equals(now)) {
            return true;
        }
        return false;
    }

    /**
     * 格式化当前时间为字符串形式
     *
     * @param date 当前时间
     * @param format 格式化文本
     * @return 字符串时间
     */
    public static String convert2StrNotCheckNull(Date date, String format) {
        if (null == date){
            return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(date);
    }

    /**
     * 获取指定年月的第一天
     *
     * @param time 格式为 yyyyMM 的字符串
     * @return 当月第一天的 Date 对象（时间：00:00:00）
     */
    public static Date getFirstDayOfMonth(String time) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(YYYYMM);
            YearMonth yearMonth = YearMonth.parse(time, formatter);

            // 获取该月第一天，并构造为当天的 00:00:00
            LocalDate firstDay = yearMonth.atDay(1);
            LocalDateTime startOfDay = firstDay.atStartOfDay();

            // 直接转换为 Date 类型
            return Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());

        } catch (Exception e) {
            log.error("解析日期失败，time={}", time, e);
            throw new CjjClientException(ErrorResponseConstants.PARSE_DATE_ERROR_CODE, ErrorResponseConstants.PARSE_DATE_ERROR_MSG);
        }
    }

    /**
     * 获取指定年月的最后一天
     *
     * @param time YYYYMM
     * @return
     */
    public static Date getLastDayOfMonth(String time) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(YYYYMM);
            YearMonth yearMonth = YearMonth.parse(time, formatter);

            // 获取该月最后一天，并构造为当天的 23:59:59
            LocalDate lastDay = yearMonth.atEndOfMonth();
            LocalDateTime endOfDay = lastDay.atTime(23, 59, 59, 999_999_999);

            // 直接转换为 Date 类型
            return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());

        } catch (Exception e) {
            log.error("解析日期失败，time={}", time, e);
            throw new CjjClientException(ErrorResponseConstants.PARSE_DATE_ERROR_CODE, ErrorResponseConstants.PARSE_DATE_ERROR_MSG);
        }
    }


    /**
     * 转换时间 yyyy-MM-dd 20160416
     *
     * @param str
     * @return
     */
    public static Date convert2Date(String str) {
        if (str == null || "".equals(str)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_WITH_HYPHEN);
        try {
            return sdf.parse(str);
        } catch (ParseException e) {
            log.error("时间转换异常", e);
            throw new CjjClientException(ErrorResponseConstants.PARSE_DATE_ERROR_CODE, ErrorResponseConstants.PARSE_DATE_ERROR_MSG);
        }
    }
}
