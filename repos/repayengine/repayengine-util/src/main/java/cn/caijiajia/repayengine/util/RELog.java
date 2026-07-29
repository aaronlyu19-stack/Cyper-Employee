package cn.caijiajia.repayengine.util;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.repayengine.util.dto.LogPackage;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;

/**
 * 已优化的日志工具，入参规范：<br />
 * id: 通常使用 uid<br />
 * traceNo: 通常使用 requestId <br />
 *
 * @author limingliang
 */
public class RELog {

    private static final String TAG_SUPPRESS_WARN = "suppressWarn";

    private final Logger log;

    private RELog(Logger logger) {
        log = logger;
    }

    public static RELog of(Logger logger) {
        return new RELog(logger);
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
        String msg = JSON.toJSONString(logBo);
        if (e != null) {
            getLogger().error(msg, e);
        } else {
            getLogger().error(msg);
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
        String msg = JSON.toJSONString(logBo);
        if (e != null) {
            getLogger().warn(msg, e);
        } else {
            getLogger().warn(msg);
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
    public void info(Object infoMsg, String id) {
        info(null, infoMsg, id, getDefaultTraceNo());
    }

    public void info(Object infoMsg, String id, String traceNo) {
        info(null, infoMsg, id, traceNo);
    }

    /**
     * @param infoMsg 推荐实例化 {@link LogPayLoad}
     */
    public void infoWithException(Throwable e, Object infoMsg) {
        info(e, infoMsg, getDefaultId(), getDefaultTraceNo());
    }

    /**
     * @param warnMsg 推荐实例化 {@link LogPayLoad}
     */
    public void suppressWarn(Throwable e, LogPayLoad warnMsg) {
        warnMsg = LogPayLoad.addTag(warnMsg, TAG_SUPPRESS_WARN);
        info(e, warnMsg, getDefaultId(), getDefaultTraceNo());
    }

    public void info(Throwable e, Object infoMsg, String id, String traceNo) {
        LogPackage logBo = LogPackage.builder()
                .traceNo(traceNo)
                .id(id)
                .msg(infoMsg)
                .build();
        String msg = JSON.toJSONString(logBo);
        if (e != null) {
            getLogger().info(msg, e);
        } else {
            getLogger().info(msg);
        }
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
