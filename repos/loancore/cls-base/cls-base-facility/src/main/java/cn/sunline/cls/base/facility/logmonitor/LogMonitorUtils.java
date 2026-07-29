package cn.sunline.cls.base.facility.logmonitor;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.sunline.cls.own.service.api.logmonitor.LogMonitorBaseBo;
import cn.sunline.cls.param.enums.LogMonitorKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/01/11 15:23
 */
@Component
public class LogMonitorUtils {
    private Logger logger = LoggerFactory.getLogger(getClass());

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
            logger.warn("监控日志打印失败");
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
            logger.warn("监控日志打印失败");
        }
    }

}
