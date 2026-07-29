package cn.caijiajia.accountingoperation.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * Date:2018/11/27
 * Time:下午10:17
 *
 * @author:lilongsheng
 */

public class DateTransUtil {
    /**
     * Date to LocalDateTime
     *
     * @param date
     * @return
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        return localDateTime;
    }

    /**
     * Date to LocalDate
     *
     * @param date
     * @return
     */
    public static LocalDate dateToLocalDate(Date date) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        return localDateTime.toLocalDate();
    }

    /**
     * Date to LocalTime
     *
     * @param date
     * @return
     */
    public static LocalTime dateToLocalTime(Date date) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        return localDateTime.toLocalTime();
    }

    /**
     * LocalDateTime to Date
     *
     * @return
     */
    public static Date localDateTimeToDate(LocalDateTime localDateTime) {
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = localDateTime.atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * LocalDate to Date
     *
     * @return
     */
    public static Date localDateToDate(LocalDate localDate) {
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = localDate.atStartOfDay().atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * LocalTime to Date
     *
     * @return
     */
    public static Date localTimeToDate(LocalDate localDate, LocalTime localTime) {
        LocalDateTime localDateTime = LocalDateTime.of(localDate, localTime);
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = localDateTime.atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * LocalDate to String
     *
     * @param localDate
     * @param formatStr
     * @return
     */
    public static String localDateToString(LocalDate localDate, String formatStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(formatStr);
        return dateTimeFormatter.format(localDate);
    }

    /**
     * LocalDate to String
     *
     * @param localDateTime
     * @param formatStr
     * @return
     */
    public static String localDateTimeToString(LocalDateTime localDateTime, String formatStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(formatStr);
        return dateTimeFormatter.format(localDateTime);
    }

    /**
     * LocalDate to String
     *
     * @param localTime
     * @param formatStr
     * @return
     */
    public static String localTimeToString(LocalTime localTime, String formatStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(formatStr);
        return dateTimeFormatter.format(localTime);
    }

    /**
     * String to LocalDateTime
     * 年月日时分秒
     *
     * @param dateTimeStr
     * @param formatStr
     * @return
     */
    public static LocalDateTime stringToLocalDateTime(String dateTimeStr, String formatStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(formatStr);
        return LocalDateTime.parse(dateTimeStr, dateTimeFormatter);
    }

    /**
     * String to LocalDateTime
     * 只有年月日
     *
     * @param dateStr
     * @param formatStr
     * @return
     */
    public static LocalDate stringToLocalDate(String dateStr, String formatStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(formatStr);
        return LocalDate.parse(dateStr, dateTimeFormatter);
    }

    /**
     * String to Date
     * @param dateStr date字符串
     * @param formatStr 时间格式
     * @return date
     */
    public static Date stringToDate(String dateStr, String formatStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(formatStr);
        return localDateToDate(LocalDate.parse(dateStr, dateTimeFormatter));
    }

}
