package cn.caijiajia.customercenter.base.util;

import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.time.*;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * 日期工具类：通过 {@link DateTimeFormatter} 操作日期和字符串的转换
 *
 * @author 付晓飞
 * @throws UnsupportedOperationException – 字符串转换操作不支持
 * @throws IllegalArgumentException - 日期转换格式不支持
 * @date 2024/5/24 10:13 上午
 */
@Slf4j
public class DateUtil {

    /**
     * 日期格式和对应的 DateTimeFormatter 的 map 集合
     */
    private static final Map<DateStyle, DateTimeFormatter> FORMATTER_MAP;

    static {
        ImmutableMap.Builder<DateStyle, DateTimeFormatter> builder = ImmutableMap.builder();
        for (DateStyle dateStyle : DateStyle.values()) {
            try {
                DateTimeFormatter formatter = DateTimeFormat.forPattern(dateStyle.getValue());
                builder.put(dateStyle, formatter.withLocale(Locale.CHINESE));
            } catch (IllegalArgumentException ex) {
                log.error("日期格式不支持，dateStyle:{}", dateStyle);
            }
        }
        FORMATTER_MAP = builder.build();
    }

    /**
     * 日期转化
     *
     * @param dateStr   日期字符串
     * @param dateStyle 格式
     * @return 转换后的日期
     */
    public static Date parseDate(String dateStr, DateStyle dateStyle) {
        if (StringUtils.isBlank(dateStr) || dateStyle == null) {
            throw new IllegalArgumentException("日期转化，输入参数有误。dateStr:" + dateStr + ",dateStyle:" + dateStyle);
        }
        Date myDate;
        try {
            myDate = getDateFormat(dateStyle).parseLocalDate(dateStr).toDate();
        } catch (UnsupportedOperationException | IllegalArgumentException ex) {
            log.warn("日期转化异常，dateStr:{},format:{}", dateStr, dateStyle, ex);
            throw ex;
        }
        return myDate;
    }

    /**
     * 校验日期字符串格式是否为传参的格式
     *
     * @param dateStr   日期字符串
     * @param dateStyle 格式
     * @return 是/否
     */
    public static boolean checkFormat(String dateStr, DateStyle dateStyle) {
        try {
            parseDate(dateStr, dateStyle);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * 日期格式化成 YYYY-MM-DD
     *
     * @param date 日期
     * @return 格式化后的日期字符串
     */
    public static String dateFormat(Date date, DateStyle dateStyle) {
        if (date == null || dateStyle == null) {
            throw new IllegalArgumentException("日期转化，输入参数有误。date:" + date + ",dateStyle:" + dateStyle);
        }
        return getDateFormat(dateStyle).print(org.joda.time.LocalDateTime.fromDateFields(date));
    }

    /**
     * 日期转化
     *
     * @param dateStr   日期字符串
     * @param dateStyle 格式
     * @return 转换后的日期
     */
    public static Date parseDate(String dateStr, DateStyle dateStyle, DateStyle... dateStyles) {
        if (StringUtils.isBlank(dateStr) || dateStyle == null) {
            throw new IllegalArgumentException("日期转化，输入参数有误。dateStr:" + dateStr + ",dateStyle:" + dateStyle);
        }
        Date myDate;
        try {
            myDate = getDateFormat(dateStyle).parseLocalDate(dateStr).toDate();
            return myDate;
        } catch (UnsupportedOperationException | IllegalArgumentException ex) {
            if (dateStyles != null) {
                for (DateStyle style : dateStyles) {
                    try {
                        myDate = getDateFormat(style).parseLocalDate(dateStr).toDate();
                        return myDate;
                    } catch (UnsupportedOperationException | IllegalArgumentException exception) {
                        log.info("日期转化异常，dateStr:{},format:{}", dateStr, style);
                    }
                }
            }
            log.warn("日期转化异常，dateStr:{},format:{},formats:{}", dateStr, dateStyle, dateStyles, ex);
            throw ex;
        }
    }


    /**
     * Date 转 LocalDateTime
     *
     * @param date 日期
     * @return LocalDateTime
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        Instant instant = date.toInstant();
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }

    /**
     * 计算两个日期相差的天数
     *
     * @param begin 开始日期
     * @param end   结束日期
     * @return 相差的天数
     */
    public static int calculateDiffDays(LocalDateTime begin, LocalDateTime end) {
        Duration duration = Duration.between(begin, end);
        return (int) duration.toDays();
    }

    /**
     * 获取日期格式对应的 DateTimeFormatter
     *
     * @param dateStyle 日期格式
     * @return 日期格式对应的 DateTimeFormatter
     */
    private static DateTimeFormatter getDateFormat(DateStyle dateStyle) throws IllegalArgumentException, UnsupportedOperationException {
        return Optional.ofNullable(FORMATTER_MAP.get(dateStyle)).orElseThrow(() -> new IllegalArgumentException("日期格式错误：" + dateStyle));
    }

    /**
     * string 类型转换成LocalDateTime
     *
     * @param date      需要转换的日期字符串
     * @param dateStyle 日期字符串的格式
     * @return 返回转换后的LocalDateTime
     */
    public static LocalDateTime stringToLocalDateTime(String date, DateStyle dateStyle) {
        java.time.format.DateTimeFormatter df = java.time.format.DateTimeFormatter.ofPattern(dateStyle.getValue());
        LocalDate localDate = LocalDate.parse(date, df);
        return localDate.atStartOfDay();
    }

    /**
     * localDateTime转为string类型
     *
     * @param localDateTime localDateTime的时间
     * @param dateStyle 格式类型
     * @return  localDateTime
     */
    public static String localDateTimeToString(LocalDateTime localDateTime, DateStyle dateStyle) {
        java.time.format.DateTimeFormatter dateTimeFormatter = java.time.format.DateTimeFormatter.ofPattern(dateStyle.getValue());
        return localDateTime.format(dateTimeFormatter);
    }

}
