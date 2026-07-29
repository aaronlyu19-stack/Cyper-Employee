package cn.caijiajia.channelcore.service.common.logmonitor;

import cn.caijiajia.channelcore.service.bo.logmonitor.LogMonitorBaseBo;
import cn.caijiajia.channelcore.service.consts.LogMonitorKey;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 日志监控服务
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class LogMonitorService {

    /**
     * 收集日志告警(字段不脱敏)
     *
     * @param logMonitorKeyEnum
     */
    public void logMonitor(LogMonitorKey logMonitorKeyEnum) {
        logMonitor(logMonitorKeyEnum, logMonitorKeyEnum.getDesc());
    }

    public void logMonitor(LogMonitorKey logMonitorKeyEnum, String desc) {
        try {
            LogMonitorBaseBo logMonitorBo = LogMonitorBaseBo.builder()
                    .caller(ParameterThreadLocal.getRequester())
                    .requestId(ParameterThreadLocal.getRequestId())
                    .bizKey(logMonitorKeyEnum.getKey())
                    .desc(desc)
                    .build();
            MetricsLogger.logJson(logMonitorKeyEnum.getKey(), logMonitorBo);
        } catch (Exception e) {
            log.warn("监控日志打印失败");
        }
    }

    /**
     * 打印自定义监控日志信息
     *
     * @param logMonitorBo
     */
    public void logMonitor(LogMonitorBaseBo logMonitorBo) {
        try {
            logMonitorBo.setCaller(ParameterThreadLocal.getRequester());
            logMonitorBo.setRequestId(ParameterThreadLocal.getRequestId());
            MetricsLogger.logJson(logMonitorBo.getBizKey(), logMonitorBo);
        } catch (Exception e) {
            log.warn("监控日志打印失败");
        }
    }

}
