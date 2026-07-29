package cn.caijiajia.loancore.common.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

/**
 * <pre>
 * 日期类工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/26
 */
public class DateUtil {

    public static final String DEFAULT_FORMAT = "yyyy-MM-dd";
    public static final String YYYY_MM_DD = "yyyyMMdd";

    /**
     * date转localDate
     *
     * @param date
     * @return
     */
    public static LocalDate toLocalDate(Date date) {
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
        return Date.from(localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * localDateTime转date
     *
     * @param localDateTime
     * @return
     */
    public static Date toDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 计算两个日期差天数
     * d1 - d2
     *
     * @param d1 日期1
     * @param d2 日期2
     * @return 日期差值
     */
    public static Integer betweenDays(Date d1, Date d2) {
        return Period.between(DateUtil.toLocalDate(d1), DateUtil.toLocalDate(d2)).getDays();
    }

    /**
     * 计算两个日期差天数
     * d2 - d1
     *
     * @param d1 日期1
     * @param d2 日期2
     * @return 日期差值
     */
    public static Integer betweenDays(LocalDate d1, LocalDate d2) {
        return Period.between(d1, d2).getDays();
    }

    /**
     * 获取当前日期时间
     * @param localDate
     * @return
     */
    public static Date getDateNow(LocalDate localDate) {
        final LocalDateTime localDateTime = LocalDateTime.of(localDate, LocalTime.now());
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 转YYYY-MM-dd
     * @param localDate 传入时间
     * @return 返回String日期
     */
    public static String convertString(LocalDate localDate,String format){
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern(format);
        return dtf2.format(localDate);
    }

    /**
     * 转YYYY-MM-dd
     * @param localDate 传入时间
     * @return 返回String日期
     */
    public static String convertString(LocalDate localDate){
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern(DEFAULT_FORMAT);
        return dtf2.format(localDate);
    }

    /**
     * 转YYYY-MM-dd
     * @param localDate 传入时间
     * @return 返回String日期
     */
    public static LocalDate convertLocalDate(String localDate){
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern(DEFAULT_FORMAT);
        return LocalDate.parse(localDate,dtf2);
    }


    /**
     * 判断目标时间（yyyyMM格式）是否是指定时间之前
     * 默认6个月
     *
     * @param targetDateStr 目标时间
     * @param monthsAgo       指定时间之前多少个月
     * @return true表示是半年之前，false表示不是
     */
    public static boolean isMonthsAgo(String targetDateStr, Integer monthsAgo) {
        // 定义日期格式器
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMM");

        try {
            // 解析目标时间
            YearMonth targetDate = YearMonth.parse(targetDateStr, formatter);

            // 获取当前时间并减去6个月
            YearMonth sixMonthsAgo = YearMonth.now().minusMonths(Optional.ofNullable(monthsAgo).orElse(6));

            // 目标时间是否早于半年前
            return targetDate.isBefore(sixMonthsAgo);
        } catch (Exception e) {
            // 处理格式错误等异常
            System.err.println("日期格式错误或解析失败: " + e.getMessage());
            return false;
        }
    }

}
