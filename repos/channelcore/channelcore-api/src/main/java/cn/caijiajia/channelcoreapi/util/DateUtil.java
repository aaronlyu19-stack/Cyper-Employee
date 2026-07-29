package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.constants.DateStyle;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

import org.joda.time.DateTime;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * <pre>
 * 日期相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Slf4j
public class DateUtil {
    /**
     * 身份证有效期格式
     */
    public static final String ID_CARD_VALID_DATE_FORMAT = "yyyy.MM.dd";
    /**
     * 身份证OCR格式
     */
    public static final String ID_CARD_VALID_DATE_FORMAT_OCR = "yyyyMMdd";
    /**
     * 身份证有效期-长期
     */
    public static final String ID_CARD_LONG_TERM = "长期";
    /**
     * 长期有效期
     */
    public static final String LONG_TERM_FORMAT_VALUE = "2999.12.31";

    /**
     * 按指定格式解析日期字符串
     *
     * @param date    日期字符串
     * @param pattern 日期格式
     * @return LocalDate
     */
    public static LocalDate parseDate(String date, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDate.parse(date, formatter);
    }

    public static String parseDate2fromt(String date, String pattern, String fromtDate) {
    	try {
    		return DateUtil.parseDate(date, pattern).format(DateTimeFormatter.ofPattern(fromtDate));
		} catch (Exception e) {
			log.warn(StrUtil.format("{}:{} 格式不匹配", date,pattern),e);
			return null;
		}
    }

    /**
     * 当前时间加时间,并按指定格式返回
     *
     * @param amountToAdd 增加的值
     * @param unit        增加的单位
     * @param pattern     日期格式
     * @return String
     */
    public static String plus(long amountToAdd, ChronoUnit unit, String pattern) {
        return LocalDateTime.now().plus(amountToAdd, unit).format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 当前时间加时间
     *
     * @param amountToAdd 增加的值
     * @param unit        增加的单位
     * @return String
     */
    public static LocalDateTime plus(long amountToAdd, ChronoUnit unit) {
        return LocalDateTime.now().plus(amountToAdd, unit);
    }

    /**
     * 当前时间减去时间
     *
     * @param amountToAdd 增加的值
     * @param unit        增加的单位
     * @return String
     */
    public static LocalDateTime minus(long amountToAdd, ChronoUnit unit) {
        return LocalDateTime.now().minus(amountToAdd, unit);
    }

    /**
     * 解析身份证有效期开始时间
     *
     * @param validDateStart 身份证有效期开始时间
     * @return LocalDate
     */
    public static LocalDate parseIdCardValidDateStart(String validDateStart) {
        return parseDate(validDateStart, ID_CARD_VALID_DATE_FORMAT);
    }

    /**
     * 解析身份证有效期结束时间
     *
     * @param validDateEnd 身份证有效期结束时间
     * @return LocalDate
     */
    public static LocalDate parseIdCardValidDateEnd(String validDateEnd) {
        if (ID_CARD_LONG_TERM.equals(validDateEnd)) {
            return parseDate(LONG_TERM_FORMAT_VALUE, ID_CARD_VALID_DATE_FORMAT);
        }
        return parseDate(validDateEnd, ID_CARD_VALID_DATE_FORMAT);
    }

    /**
     * 拿指定的时间，加上传入的时间
     *
     * @param localDateTime
     * @param amountToAdd
     * @param unit
     * @return
     */
    public static LocalDateTime plus(LocalDateTime localDateTime, long amountToAdd, ChronoUnit unit) {
        return localDateTime.plus(amountToAdd, unit);
    }

    /**
     * 返回的时间是当天0点,并不是前一天23点59分59秒
     *
     * @param date 指定时间
     * @return 当天0点
     */
    public static Date getStartDateTimeOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay().toDate();
    }

    /**
     * 当前时间
     *
     * @param dateStyle 时间格式
     * @return 时间字符串
     */
    public static String currentTime(DateStyle dateStyle) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(dateStyle.getPattern()));
    }

    /**
     * 时间戳转LocalDateTime
     *
     * @param timestamp 时间戳
     * @return LocalDateTime
     */
    public static LocalDateTime parseLocalDateTime(long timestamp) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
    }

    /**
     * date转localDate
     *
     * @param date
     * @return
     */
    public static LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        if (date instanceof java.sql.Date) {
            return ((java.sql.Date) date).toLocalDate();
        }
        return date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * date转localDateTime
     *
     * @param date
     * @return
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        if (date instanceof java.sql.Date) {
            return ((java.sql.Date) date).toLocalDate().atStartOfDay();
        }
        return date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * localDate转date
     *
     * @param localDate
     * @return
     */
    public static Date toDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return Date.from(localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * localDateTime转date
     *
     * @param localDateTime 日期时间
     * @return Date
     */
    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 日期格式化
     *
     * @param localDateTime 日期时间
     * @param pattern       格式
     * @return String
     */
    public static String format(LocalDateTime localDateTime, String pattern) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 日期格式化
     *
     * @param localDate 日期
     * @param pattern   格式
     * @return String
     */
    public static String format(LocalDate localDate, String pattern) {
        if (localDate == null) {
            return null;
        }
        return localDate.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 加分钟
     *
     * @param date
     * @param minute
     * @return
     */
    public static Date plusMinute(Date date, int minute) {
        return new DateTime(date).plusMinutes(minute).toDate();
    }

    /**
     * 获取当天零点时间对应的 LocalDateTime
     *
     * @return LocalDateTime
     */
    public static LocalDateTime getStartOfDay() {
        return LocalDate.now().atStartOfDay();
    }

    /**
     * 获取前一天零点时间对应的 LocalDateTime
     *
     * @return LocalDateTime
     */
    public static LocalDateTime yesterday() {
        return LocalDate.now().atStartOfDay().minusDays(1);
    }

    /**
     * 时间转时间戳
     *
     * @param localDateTime 时间
     * @return 时间戳
     */
    public static Long toEpochMilli(LocalDateTime localDateTime) {
        return localDateTime == null ? null : localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * 时间转时间戳
     *
     * @param localDate 时间
     * @return 时间戳
     */
    public static Long toEpochMilli(LocalDate localDate) {
        return localDate == null ? null : localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * 计算两个 LocalDateTime 对象相差的毫秒值
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 相差的毫秒值
     */
    public static long getDifferenceInMillis(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        // 计算相差的毫秒值
        return toEpochMilli(endTime) - toEpochMilli(startTime);
    }

    /**
     * 长期时间: 2999.12.31 00:00:00
     *
     * @return 长期时间
     */
    public static LocalDateTime longTime() {
        final LocalDate localDate = parseDate(LONG_TERM_FORMAT_VALUE, ID_CARD_VALID_DATE_FORMAT);
        return localDate.atStartOfDay();
    }

}
