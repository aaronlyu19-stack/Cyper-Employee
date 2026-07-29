package cn.caijiajia.fundcore.service.reconv2.monitor;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.util.LogMonitorUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * @author MJC
 * @create 2022/2/21
 * @desc 对账日志监控
 **/

public class ReconLogMonitor {

    private final static String MONITOR_KEY_BANK = "bank";
    private final static String MONITOR_KEY_ORDER_NO = "orderNo";
    private final static String MONITOR_KEY_STAGE_NO = "stageNo";
    private final static String MONITOR_KEY_MSG = "msg";

    public static final String RECON_ERROR = "fundcore_log_monitor_recon_error";

    /**
     * 监控异常信息
     *
     * @param bank
     * @param stageOrderNo
     * @param stageNo
     * @param msg
     *
     */
    public static void recordLog(String bank, String stageOrderNo, Integer stageNo,String msg) {
        // 增加日志监控
        LogMonitorUtil.log(RECON_ERROR, () -> {
            Map<String, String> paramsMap = new HashMap<>(8);
            paramsMap.put(MONITOR_KEY_BANK, bank);
            paramsMap.put(MONITOR_KEY_ORDER_NO, stageOrderNo);
            paramsMap.put(MONITOR_KEY_STAGE_NO, String.valueOf(stageNo));
            paramsMap.put(MONITOR_KEY_MSG, msg);
            return paramsMap;
        });
    }

    /**
     * 监控异常信息
     *
     * @param repayPlanItemBo
     * @param msg
     */
    public static void recordLog(RepayPlanItemBo repayPlanItemBo, String msg) {
        // 增加日志监控
        LogMonitorUtil.log(RECON_ERROR, () -> {
            Map<String, String> paramsMap = new HashMap<>(8);
            paramsMap.put(MONITOR_KEY_BANK, repayPlanItemBo.getFund());
            paramsMap.put(MONITOR_KEY_ORDER_NO, repayPlanItemBo.getStageOrderNo());
            paramsMap.put(MONITOR_KEY_STAGE_NO, String.valueOf(repayPlanItemBo.getStageNo()));
            paramsMap.put(MONITOR_KEY_MSG, msg);
            return paramsMap;
        });
    }

}
