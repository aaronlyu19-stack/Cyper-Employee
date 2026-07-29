package cn.caijiajia.fundcore.service.fundcore.clearing.monitor;

import cn.caijiajia.fundcore.util.LogMonitorUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * @author MJC
 * @create 2022/2/21 
 * @desc 二清日志监控
 **/

public class ClearingLogMonitor {

    private final static String MONITOR_KEY_BANK = "bank";
    private final static String MONITOR_KEY_ORDER_NO = "orderNo";
    private final static String MONITOR_KEY_STAGE_NO = "stageNo";

    /**
     * 监控二清异常信息
     * @param bank
     * @param stageOrderNo
     */
    public static void recordLog(String bank,String stageOrderNo,Integer stageNo) {
        // 增加日志监控
        LogMonitorUtil.log(LogMonitorUtil.CLEARING_ADJUST_ERROR, () -> {
            Map<String, String> paramsMap = new HashMap<>(8);
            paramsMap.put(MONITOR_KEY_BANK, bank);
            paramsMap.put(MONITOR_KEY_ORDER_NO, stageOrderNo);
            paramsMap.put(MONITOR_KEY_STAGE_NO, String.valueOf(stageNo));
            return paramsMap;
        });
    }

    /**
     * 监控子分期二清异常信息
     * @param bank
     * @param stageOrderNo
     */
    public static void recordSubPlanLog(String bank,String stageOrderNo,Integer stageNo) {
        // 增加日志监控
        LogMonitorUtil.log(LogMonitorUtil.SUB_PLAN_CLEARING_ADJUST_ERROR, () -> {
            Map<String, String> paramsMap = new HashMap<>(8);
            paramsMap.put(MONITOR_KEY_BANK, bank);
            paramsMap.put(MONITOR_KEY_ORDER_NO, stageOrderNo);
            paramsMap.put(MONITOR_KEY_STAGE_NO, String.valueOf(stageNo));
            return paramsMap;
        });
    }


}
