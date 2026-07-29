package cn.caijiajia.repayfront.util;

import com.google.common.annotations.VisibleForTesting;

import java.time.LocalTime;

/**
 * @author liMingLiang
 * @date 2020/4/21
 */
public class TimeUtils {

    private TimeUtils() {
    }

    /**
     * 判断当前时间是否在指定时间范围内，闭区间
     */
    public static boolean timeInRange(LocalTime start, LocalTime end) {
        return timeInRange(start, end, LocalTime.now());
    }

    /**
     * 判断当前时间是否在指定时间范围内，闭区间
     */
    @VisibleForTesting
    static boolean timeInRange(LocalTime start, LocalTime end, LocalTime now) {
        if (start.equals(now) || end.equals(now)) {
            return true;
        }
        if (start.isBefore(end)) {
            return now.isAfter(start) && now.isBefore(end);
        }
        if (start.isAfter(end)) {
            return now.isAfter(start) || now.isBefore(end);
        }
        return true;
    }
}
