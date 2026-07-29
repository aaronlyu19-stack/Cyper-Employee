package cn.caijiajia.repayengine.util;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

/**
 * @author houjun
 * @date 2018/9/3 15:52
 * @see RELog
 * @deprecated 请使用 {@link RELog}
 */
@Slf4j
@Deprecated
public class RELogger {

    private static RELogger instance = new RELogger();

    private RELogger() {

    }

    public static RELogger getInstance() {
        return instance;
    }

    /**
     * 打印 error 日志
     * 注：根据异常进行判断，智能降低报警级别，所以可能最终打印 warn 日志
     */
    public void logError(Throwable e, String errorMsg, String uid, String requestId) {
        LogBo logBo = LogBo.builder()
                .requestId(requestId)
                .uid(uid)
                .errorMsg(errorMsg)
                .build();

        if (e != null) {
            logNormalize(JSON.toJSONString(logBo), e);
        } else {
            log.error(JSON.toJSONString(logBo));
        }
    }

    /**
     * 打印正确级别的日志
     */
    private void logNormalize(String errorMsg, Throwable e) {
        if (e instanceof RuntimeException) {
            log.warn(errorMsg, e);
        } else {
            log.error(errorMsg, e);
        }
    }

    public void logWarn(Throwable e, String warnMsg, String uid, String requestId) {
        LogBo logBo = LogBo.builder()
                .requestId(requestId)
                .uid(uid)
                .errorMsg(warnMsg)
                .build();

        if (e != null) {
            log.warn(JSON.toJSONString(logBo), e);
        } else {
            log.warn(JSON.toJSONString(logBo));
        }
    }

    public void logError(Throwable e, String errorMsg) {
        logError(e, errorMsg, ParameterThreadLocal.getUid(), ParameterThreadLocal.getRequestId());
    }

    public void logError(Throwable e, String errorMsg, String uid) {
        logError(e, errorMsg, uid, ParameterThreadLocal.getRequestId());
    }

    public void logWarn(Throwable e, String warnMsg) {
        logWarn(e, warnMsg, ParameterThreadLocal.getUid(), ParameterThreadLocal.getRequestId());
    }

    public void logWarn(Throwable e, String warnMsg, String uid) {
        logWarn(e, warnMsg, uid, ParameterThreadLocal.getRequestId());
    }
}
