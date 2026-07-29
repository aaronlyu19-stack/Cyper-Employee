package cn.caijiajia.accountingoperation.log;

import cn.caijiajia.accountingoperation.bo.log.AoLogMonitorBo;
import cn.caijiajia.accountingoperation.common.LogMonitorKeyEnum;
import cn.caijiajia.accountingoperation.constant.log.AoLogMonitorEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * 日志收集工具类
 */
@Slf4j
public class LogMonitorUtils {

    /**
     * 收集日志告警(字段不脱敏)
     * @param logMonitorKeyEnum
     */
    public static void logMonitor(AoLogMonitorEnum logMonitorKeyEnum) {
        logMonitor(logMonitorKeyEnum, null);
    }

    /**
     * 收集日志告警(字段不脱敏)
     * @param bizKey 业务Key
     * @param desc 业务描述
     */
    public static void logMonitor(String bizKey, String desc){
        AoLogMonitorBo aoLogMonitorBo = new AoLogMonitorBo();
        aoLogMonitorBo.setBizKey(bizKey);
        aoLogMonitorBo.setDesc(desc);
        aoLogMonitorBo.setExt(null);
        logMonitor(aoLogMonitorBo);
    }


    private static void logMonitor(AoLogMonitorEnum logMonitorKeyEnum, String ext) {
        AoLogMonitorBo aoLogMonitorBo = new AoLogMonitorBo();
        aoLogMonitorBo.setBizKey(logMonitorKeyEnum.getValue());
        aoLogMonitorBo.setDesc(logMonitorKeyEnum.getDesc());
        aoLogMonitorBo.setExt(ext);
        logMonitor(aoLogMonitorBo);
    }

    public static void logMonitor(AoLogMonitorBo logMonitorBo) {
        try {
            logMonitorBo.setRequestId(ParameterThreadLocal.getRequestId());
            if (StringUtils.isBlank(logMonitorBo.getExt())) {
                logMonitorBo.setExt(logMonitorBo.getDesc());
            }
            MetricsLogger.logJson(logMonitorBo.getBizKey(), logMonitorBo);
        } catch (Exception e) {
            log.warn("监控日志打印失败");
        }
    }

    /**
     * bizflow耗时监控日志
     * @param logMonitorKeyEnum
     * @param startTim
     */
    public static void bizflowLogMonitor(LogMonitorKeyEnum logMonitorKeyEnum, long startTim) {
        AoLogMonitorBo bizflowMonitorBo = AoLogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .consumeTime(System.currentTimeMillis() - startTim)
                .build();
        logMonitor(bizflowMonitorBo);
    }

    /**
     * bizflow耗时监控日志
     * @param startTim
     */
    public static void bizflowLogMonitor(String bizKey, String desc, long startTim) {
        AoLogMonitorBo bizflowMonitorBo = AoLogMonitorBo.builder()
                .bizKey(bizKey)
                .desc(desc)
                .consumeTime(System.currentTimeMillis() - startTim)
                .build();
        logMonitor(bizflowMonitorBo);
    }

}
