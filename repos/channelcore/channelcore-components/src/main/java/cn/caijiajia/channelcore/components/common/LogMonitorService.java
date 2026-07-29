package cn.caijiajia.channelcore.components.common;

import cn.caijiajia.channelcore.components.constants.LogMonitorKey;
import cn.caijiajia.channelcore.components.domain.logmonitor.LogMonitorBaseBo;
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
     * @param logMonitorKeyEnum 日志类型
     */
    public void logMonitor(LogMonitorKey logMonitorKeyEnum) {
        logMonitor(logMonitorKeyEnum, logMonitorKeyEnum.getDesc());
    }

    /**
     * 收集日志告警
     * @param logMonitorKeyEnum 日志类型
     * @param desc 描述
     */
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
}
