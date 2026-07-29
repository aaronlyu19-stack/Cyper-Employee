package cn.caijiajia.repayengine.util;

/**
 * @desc：TODO
 * @date：2019-08-05 15:13
 * @author：lujie
 */

import org.apache.commons.lang.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * @desc：TODO
 * @date：2019-05-20 14:11
 * @author：lujie
 */
public class DateUtil {
    private static DateTimeFormatter defaultDateFmt = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static DateTimeFormatter defaultTimeFmt = DateTimeFormatter.ofPattern("HH:mm:ss:SSS");
    private static ZoneId defaultZoneId = ZoneId.systemDefault();
    public static final String LONG_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String SHORT_DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_YYMMDD_FORMAT = "yyyyMMdd";
    public static final String DATE_YYMMDDHH_FORMAT = "yyyyMMddHHmmss";

    /**
     * 日期字符串转换为 LocalDate，默认格式 yyyyMMdd
     *
     * @param dateStr 日期字符串
     */
    public static LocalDate toLocalDate(String dateStr) {
        return toLocalDate(dateStr, defaultDateFmt);
    }


    /**
     * 时间字符串转换为 LocalTime，默认格式 HH:mm:ss:SSS
     *
     * @param timeStr 时间字符串
     */
    public static LocalTime toLocalTime(String timeStr) {
        return toLocalTime(timeStr, defaultTimeFmt);
    }

    /**
     * 日期字符串转换为 LocalDate，指定格式 fmt
     *
     * @param dateStr 日期字符串
     * @param fmt     日期字符串格式
     */
    public static LocalDate toLocalDate(String dateStr, DateTimeFormatter fmt) {
        return LocalDate.parse(dateStr, fmt);
    }

    /**
     * 时间字符串转换为 LocalTime，指定格式 fmt
     *
     * @param timeStr 时间字符串
     * @param fmt     时间字符串格式
     */
    public static LocalTime toLocalTime(String timeStr, DateTimeFormatter fmt) {
        return LocalTime.parse(timeStr, fmt);
    }

    /**
     * 日切格式互相转换
     */
    public static Date toDate(LocalDateTime dateTime) {

        return dateTime == null ? toDate(LocalDateTime.now()) : Date.from(dateTime.atZone(defaultZoneId).toInstant());
    }

    /**
     * 日切格式互相转换
     */
    public static Date toDateOrNull(LocalDateTime dateTime) {

        return dateTime == null ? null : Date.from(dateTime.atZone(defaultZoneId).toInstant());
    }

    /**
     * 日切格式互相转换
     */
    public static LocalDateTime toLocalDateTime(Date dateTime) {
        return dateTime.toInstant().atZone(defaultZoneId).toLocalDateTime();
    }

    /**
     * 获取当天剩余时间
     *
     * @param unit 时间计量单位
     * @return 按照时间计量单位计算的剩余时间
     */
    public static long getLeftTimeofDay(ChronoUnit unit) {
        return between(LocalDateTime.now(),
                LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0), unit);
    }

    /**
     * 计算两个指定时间之间的时间间隔
     *
     * @param date1 时间
     * @param date2 时间
     * @param unit  时间计量单位，默认按照秒计量
     * @return 按照时间计量单位计算的剩余时间
     */
    public static long between(LocalDateTime date1, LocalDateTime date2,
                               ChronoUnit unit) {
        switch (unit) {
            case NANOS:
                return ChronoUnit.NANOS.between(date1, date2);
            case MICROS:
                return ChronoUnit.MICROS.between(date1, date2);
            case MILLIS:
                return ChronoUnit.MILLIS.between(date1, date2);
            case MINUTES:
                return ChronoUnit.MINUTES.between(date1, date2);
            case HOURS:
                return ChronoUnit.HOURS.between(date1, date2);
            case HALF_DAYS:
                return ChronoUnit.HALF_DAYS.between(date1, date2);
            case DAYS:
                return ChronoUnit.DAYS.between(date1, date2);
            case WEEKS:
                return ChronoUnit.WEEKS.between(date1, date2);
            case MONTHS:
                return ChronoUnit.MONTHS.between(date1, date2);
            case YEARS:
                return ChronoUnit.YEARS.between(date1, date2);
            default:
                return ChronoUnit.SECONDS.between(date1, date2);
        }
    }

    /**
     * 日期字符串转换为 LocalDate，指定格式 fmt
     *
     * @param date 日期
     * @return 日期字符串, 默认 yyyyMMdd 格式
     */
    public static String toString(LocalDate date) {
        return date.format(defaultDateFmt);
    }


    public static Date localDate2Date(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * 为一个日期加上指定分钟数
     *
     * @param aDate
     * @param minutesNum 分钟数
     * @return
     */
    public static Date addMinutes(Date aDate, int minutesNum) {
        if (aDate == null) {
            return null;
        }
        return toDate(toLocalDateTime(aDate).plusMinutes(minutesNum));
    }

    /**
     * 为一个日期加上指定小时数
     *
     * @param aDate
     * @param hour  小时
     * @return
     */
    public static Date addHours(Date aDate, int hour) {
        if (aDate == null) {
            return null;
        }
        return toDate(toLocalDateTime(aDate).plusHours(hour));
    }

    /**
     * 为一个日期加上指定天数
     *
     * @param aDate
     * @param days 天数
     * @return
     */
    public static Date addDays(Date aDate, int days) {
        if (aDate == null) {
            return null;
        }
        return toDate(toLocalDateTime(aDate).plusDays(days));
    }

    /**
     * 为一个日期减去指定小时
     *
     * @param aDate
     * @param hour  小时
     * @return
     */
    public static Date minusHours(Date aDate, int hour) {
        if (aDate == null) {
            return null;
        }
        return toDate(toLocalDateTime(aDate).minusHours(hour));
    }

    /**
     * 将一个符合'yyyy-MM-dd HH:mm:ss'格式的字串解析成日期型
     *
     * @param aDateStr
     * @return
     */
    public static final Date parseLongDateString(String aDateStr) {
        return parser(aDateStr, LONG_DATE_FORMAT);
    }

    /**
     * 将一个符合'yyyy-MM-dd HH:mm:ss'格式的字串解析成日期型
     *
     * @param aDateStr
     * @return
     */
    public static final LocalDateTime parseDateString(String aDateStr) {
        return toLocalDateTime(parser(aDateStr, LONG_DATE_FORMAT));
    }

    /**
     * 将一个符合指定格式的字串解析成日期型
     *
     * @param aDateStr
     * @param formatter
     * @return
     */
    public static final Date parser(String aDateStr, String formatter) {
        if (StringUtils.isBlank(aDateStr)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(formatter);
        // 严格验证日期
        sdf.setLenient(false);
        try {
            return sdf.parse(aDateStr);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 将一个日期型转换为'yyyy-MM-dd HH:mm:ss'格式字串
     *
     * @param aDate
     * @return
     */
    public static final String toLongDateString(Date aDate) {
        return toFormatDateString(aDate, LONG_DATE_FORMAT);
    }

    /**
     * 将一个日期型转换为指定格式字串
     *
     * @param aDate
     * @param formatStr
     * @return
     */
    public static final String toFormatDateString(Date aDate, String formatStr) {
        if (aDate == null)
            return StringUtils.EMPTY;
        return new SimpleDateFormat(formatStr).format(aDate);

    }

    /**
     * 将一个日期型转换为'yyyy-MM-dd'格式字串
     * aDate 为null时取当前时间
     * @param aDate
     * @return
     */
    public static final String toShortDateString(Date aDate) {
        return toFormatDateString(aDate, SHORT_DATE_FORMAT);
    }

    public static final String toShortDateString() {
        return toShortDateString(getNowDate());
    }

    public static Date getNowDate(){
        return new Date();
    }


    /**
     * 只比较年月日，不比较后面的时间
     * @param first
     * @param second
     * @return first是否大于second
     */
    public static boolean firstDateAfterSecond(Date first, Date second) {
        return compareDate(first, second) > 0;
    }

    /**
     * 比较两个 Date，只比较年月日
     *
     * @param first  first date
     * @param second second date
     * @return 如果两个 date 是同一天 return 0
     * @return 如果 first 日期在 second 前面 return -1
     * @return 如果 first 日期在 second 后面 return  1
     */
    public static int compareDate(Date first, Date second) {
        org.joda.time.LocalDate firstDate = new org.joda.time.LocalDate(first);
        org.joda.time.LocalDate secondDate = new org.joda.time.LocalDate(second);

        if (firstDate.isBefore(secondDate)) {
            return -1;
        }
        if (firstDate.isEqual(secondDate)) {
            return 0;
        }
        return 1;

    }


}
