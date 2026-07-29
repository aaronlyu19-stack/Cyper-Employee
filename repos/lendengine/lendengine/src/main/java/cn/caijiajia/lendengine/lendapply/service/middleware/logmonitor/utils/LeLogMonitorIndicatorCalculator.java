package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.utils;

import java.time.Duration;

/**
 * @author limingliang
 */
public class LeLogMonitorIndicatorCalculator {

    private LeLogMonitorIndicatorCalculator() {
    }

    public static String calcTagForBizFlowTimeout(Duration duration) {
        long days = duration.toDays();
        if (days > 0) {
            return "「执行超时天数 『" + days + "』」";
        }
        long hours = duration.toHours();
        if (hours > 0) {
            return "「执行超时小时 『" + hours + "』」";
        }
        return "「执行超时分钟 『" + duration.toMinutes() + "』」";

    }
}
