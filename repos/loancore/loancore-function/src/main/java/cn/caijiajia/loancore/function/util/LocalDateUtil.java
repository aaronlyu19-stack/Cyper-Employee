package cn.caijiajia.loancore.function.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/1 7:27 PM
 */
public class LocalDateUtil {

    /**
     * 计算日期间隔
     *
     * @param before 前
     * @param after  后
     * @return  after - before (day)
     */
    public static int betweenDay(LocalDate before, LocalDate after){
        return (int) ChronoUnit.DAYS.between(before, after);
    }


    /**
     * 计算日期间隔
     *
     * @param before 前
     * @param after  后
     * @return  after - before (day)
     */
    public static int betweenDay(LocalDateTime before, LocalDateTime after){
        return betweenDay(before.toLocalDate(), after.toLocalDate());
    }

    /**
     *
     * @param targetDate 指定日期
     * @return 指定日期的当前时间结果
     */
    public static LocalDateTime nowWithTargetDate(LocalDate targetDate) {
        return LocalDateTime.now().with(targetDate);
    }


    /**
     * 转换日期为Date
     */
    public static Date toDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        Instant instant = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        return Date.from(instant);
    }

    /**
     * 转换日期为Date
     */
    public static Date toDate(LocalDateTime localDate) {
        if (localDate == null) {
            return null;
        }
        Instant instant = localDate.atZone(ZoneId.systemDefault()).toInstant();
        return Date.from(instant);
    }
}
