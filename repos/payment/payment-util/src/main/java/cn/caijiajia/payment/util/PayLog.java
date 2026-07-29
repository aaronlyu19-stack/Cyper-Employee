package cn.caijiajia.payment.util;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;

/**
 * 已优化的日志工具，入参规范：<br />
 * id: 通常使用 uid<br />
 * traceNo: 通常使用 requestId <br />
 *
 * @author limingliang
 */
public class PayLog {

    private final Logger log;

    private PayLog(Logger logger) {
        log = logger;
    }

    public static PayLog of(Logger logger) {
        return new PayLog(logger);
    }

    /**
     * @param errorMsg 推荐实例化 {@link LogPayLoad}
     */
    public void error(Throwable e, Object errorMsg) {
        error(e, errorMsg, getDefaultId(), getDefaultTraceNo());
    }

    /**
     * @param errorMsg 推荐实例化 {@link LogPayLoad}
     */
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

    /**
     * @param warnMsg 推荐实例化 {@link LogPayLoad}
     */
    public void warn(Throwable e, Object warnMsg) {
        warn(e, warnMsg, getDefaultId(), getDefaultTraceNo());
    }

    /**
     * @param warnMsg 推荐实例化 {@link LogPayLoad}
     */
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
     * @param infoMsg 推荐实例化 {@link LogPayLoad}
     */
    public void info(Object infoMsg) {
        info(null, infoMsg, getDefaultId(), getDefaultTraceNo());
    }

    /**
     * @param infoMsg 推荐实例化 {@link LogPayLoad}
     */
    public void infoWithException(Throwable e, Object infoMsg) {
        info(e, infoMsg, getDefaultId(), getDefaultTraceNo());
    }

    /**
     * @param infoMsg 推荐实例化 {@link LogPayLoad}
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

    public void debugOnly(Object errorMsg) {
        error(null, errorMsg, getDefaultId(), getDefaultTraceNo());
    }

    private String getDefaultId() {
        return ParameterThreadLocal.getUid();
    }

    private String getDefaultTraceNo() {
        return ParameterThreadLocal.getRequestId();
    }

    private Logger getLogger() {
        return log;
    }
}
