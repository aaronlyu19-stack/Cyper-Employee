package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-04-08
 */
public class TimeUtils {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    private TimeUtils() {
    }

    public static boolean overtime(Date time) {
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(time.toInstant(), ZoneId.systemDefault());
        return launchDateTime.plusMinutes(30).isBefore(LocalDateTime.now());
    }

    public static boolean overtimeByDay(Date time, int day) {
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(time.toInstant(), ZoneId.systemDefault());
        return launchDateTime.plusDays(day).isBefore(LocalDateTime.now());
    }

    /**
     * time + hour < now
     *
     * @param time
     * @param hour
     * @return
     */
    public static boolean overtimeByHour(Date time, int hour) {
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(time.toInstant(), ZoneId.systemDefault());
        return launchDateTime.plusHours(hour).isBefore(LocalDateTime.now());
    }

    /**
     * time + minute < now
     *
     * @param time
     * @param minute
     * @return
     */
    public static boolean overtimeByMinute(Date time, int minute) {
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(time.toInstant(), ZoneId.systemDefault());
        return launchDateTime.plusMinutes(minute).isBefore(LocalDateTime.now());
    }

    /**
     * time + second < now
     *
     * @param time
     * @param second
     * @return
     */
    public static boolean overtimeBySecond(Date time, int second) {
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(time.toInstant(), ZoneId.systemDefault());
        return launchDateTime.plusSeconds(second).isBefore(LocalDateTime.now());
    }

    public static boolean timeNotInRange(String startStr, String endStr) {
        LocalTime start = null;
        LocalTime end = null;
        try {
            if (StringUtils.isNotBlank(startStr)) {
                start = LocalTime.parse(startStr, TIME_FORMATTER);
            }
            if (StringUtils.isNotBlank(endStr)) {
                end = LocalTime.parse(endStr, TIME_FORMATTER);
            }
        } catch (DateTimeParseException e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.CONFIG_WECHAT_REFUND_OPEN_TIME_ERROR, "start:" + startStr + "end:" + endStr);
        }
        LocalTime now = LocalTime.now();
        if (start == null && end == null) {
            return false;
        }
        if (start == null) {
            return now.isAfter(end);
        }
        if (end == null) {
            return now.isBefore(start);
        }
        return timeNotInRange(start, end, now);
    }

    private static boolean timeNotInRange(LocalTime start, LocalTime end, LocalTime now) {
        if (start.isBefore(end)) {
            return now.isBefore(start) || now.isAfter(end);
        }
        if (start.isAfter(end)) {
            return now.isBefore(start) && now.isAfter(end);
        }
        return true;
    }
}
