package cn.sunline.cls.base.facility.aspect.executetime;

import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.own.service.api.logmonitor.ExecuteTimeLogInfo;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.common.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StopWatch;

public class ExecuteTimeAspect {

    @Autowired
    private LogMonitorUtils logMonitorUtils;

    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        ExecuteTime executeTime = signature.getMethod().getAnnotation(ExecuteTime.class);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Object proceed = pjp.proceed();
        stopWatch.stop();

        ExecuteTimeLogInfo logInfo = new ExecuteTimeLogInfo();
        logInfo.setExecuteTimeName(executeTime.name());
        logInfo.setTotalTimeMillis(stopWatch.getTotalTimeMillis());
        logInfo.setBizKey(StringUtils.defaultIfBlank(executeTime.logKey(), LogMonitorKey.HBASE_DATA_EXEUTE_TIME.getKey()));
        logInfo.setDesc(StringUtils.defaultIfBlank(executeTime.desc(), LogMonitorKey.HBASE_DATA_EXEUTE_TIME.getDesc()));
        logMonitorUtils.logMonitor(logInfo);

        return proceed;
    }
}