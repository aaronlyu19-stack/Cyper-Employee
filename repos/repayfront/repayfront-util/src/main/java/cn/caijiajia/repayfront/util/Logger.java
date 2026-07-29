package cn.caijiajia.repayfront.util;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.repayfront.util.dto.LogPackage;
import com.alibaba.fastjson.JSON;

/**
 * 已优化的日志工具，入参规范：<br />
 * id: 通常使用 uid<br />
 * traceNo: 通常使用 requestId <br />
 *
 * @author limingliang
 */
public class Logger {

    private final org.slf4j.Logger log;

    private Logger(org.slf4j.Logger logger) {
        log = logger;
    }

    public static Logger of(org.slf4j.Logger logger) {
        return new Logger(logger);
    }

    public void error(Throwable e, Object errorMsg) {
        error(e, errorMsg, getDefaultId(), getDefaultTraceNo());
    }

    public void error(Throwable e, Object errorMsg, String id) {
        error(e, errorMsg, id, getDefaultTraceNo());
    }

    public void error(Throwable e, Object errorMsg, String id, String traceId) {
        LogPackage logBo = LogPackage.builder()
                .traceNo(traceId)
                .id(id)
                .msg(errorMsg)
                .build();

        if (e != null) {
            getLogger().error(JSON.toJSONString(logBo), e);
        } else {
            getLogger().error(JSON.toJSONString(logBo));
        }
    }

    public void warn(Throwable e, Object warnMsg) {
        warn(e, warnMsg, getDefaultId(), getDefaultTraceNo());
    }

    public void warn(Throwable e, Object warnMsg, String id) {
        warn(e, warnMsg, id, getDefaultTraceNo());
    }

    public void warn(Throwable e, Object warnMsg, String id, String traceNo) {
        LogPackage logBo = LogPackage.builder()
                .traceNo(traceNo)
                .id(id)
                .msg(warnMsg)
                .build();

        if (e != null) {
            getLogger().warn(JSON.toJSONString(logBo), e);
        } else {
            getLogger().warn(JSON.toJSONString(logBo));
        }
    }

    /**
     * @param infoMsg 推荐实例化
     */
    public void info(Object infoMsg) {
        info(null, infoMsg, getDefaultId(), getDefaultTraceNo());
    }

    /**
     * @param infoMsg 推荐实例化
     */
    public void info(Object infoMsg, String id) {
        info(null, infoMsg, id, getDefaultTraceNo());
    }

    public void info(Object infoMsg, String id, String traceNo) {
        info(null, infoMsg, id, traceNo);
    }

    public void info(Throwable e, Object infoMsg, String id, String traceNo) {
        LogPackage logBo = LogPackage.builder()
                .traceNo(traceNo)
                .id(id)
                .msg(infoMsg)
                .build();

        if (e != null) {
            getLogger().info(JSON.toJSONString(logBo), e);
        } else {
            getLogger().info(JSON.toJSONString(logBo));
        }
    }

    private String getDefaultId() {
        return ParameterThreadLocal.getUid();
    }

    private String getDefaultTraceNo() {
        return ParameterThreadLocal.getRequestId();
    }

    private org.slf4j.Logger getLogger() {
        return log;
    }

    /**
     * @param debugMsg 推荐实例化
     */
    public void debug(Object debugMsg) {
        debug(null, debugMsg, getDefaultId(), getDefaultTraceNo());
    }

    /**
     * @param debugMsg 推荐实例化
     */
    public void debug(Object debugMsg, String id) {
        debug(null, debugMsg, id, getDefaultTraceNo());
    }

    public void debug(Object debugMsg, String id, String traceNo) {
        debug(null, debugMsg, id, traceNo);
    }

    public void debug(Throwable e, Object debugMsg, String id, String traceNo) {
        LogPackage logBo = LogPackage.builder()
                .traceNo(traceNo)
                .id(id)
                .msg(debugMsg)
                .build();

        if (e != null) {
            getLogger().debug(JSON.toJSONString(logBo), e);
        } else {
            getLogger().debug(JSON.toJSONString(logBo));
        }
    }
}
