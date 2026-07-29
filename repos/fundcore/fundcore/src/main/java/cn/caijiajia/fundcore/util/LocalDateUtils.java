package cn.caijiajia.fundcore.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

/**
 * Java8的LocalDate与Date的转换
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 14:23
 * @Version 1.0
 **/
public  class LocalDateUtils {

    /**
     * localDate 2  string
     * @param localDate
     * @param dateStyle
     * @return
     */
    public static String localDate2String(LocalDate localDate,DateStyle dateStyle) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(dateStyle.getValue());
        if (null == localDate) {
            return null;
        }
        return df.format(localDate);
    }

    /**
     * Date转LocalDate
     *
     * @param dateString
     * @return
     */
    public static LocalDate stringToLocalDate(String dateString,String dateStyle) {
        return  LocalDate.parse(dateString, DateTimeFormatter.ofPattern(dateStyle));
    }

    /**
     * Date转LocalDate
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
     * Date转LocalDateTime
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
     * LocalDate转Date
     * @param localDate
     * @return
     */
    public static Date localDate2Date(LocalDate localDate) {
        if(null == localDate) {
            return null;
        }
        ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * LocalDate转Date
     *
     * @param localDate
     * @return
     */
    public static Date localDateToDate(LocalDate localDate) {
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = localDate.atStartOfDay().atZone(zone).toInstant();
        return Date.from(instant);
    }

    public static Date addDay(Date date, Integer day) {
        if(date == null) {
            return null;
        }
        return localDateToDate(dateToLocalDate(date).plusDays(Optional.ofNullable(day).orElse(0)));
    }

    public static Date dateTimeToDate(LocalDateTime localDateTime) {
        // 将LocalDateTime与默认时区结合以创建ZonedDateTime
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());

        // 将ZonedDateTime转换为Instant
        Instant instant = zonedDateTime.toInstant();

        // 使用Date.from()方法将Instant转换为Date
        Date date = Date.from(instant);

        return date;
    }

    public static void main(String[] args) {
        System.out.println(DateUtils.dateToString(dateTimeToDate(LocalDateTime.now()), DateStyle.YYYY_MM_DD_HH_MM_SS));
    }
}
