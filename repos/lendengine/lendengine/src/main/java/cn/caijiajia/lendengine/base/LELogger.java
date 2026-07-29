package cn.caijiajia.lendengine.base;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import lombok.extern.slf4j.Slf4j;

/**
 * @author houjun
 * @since 2018/9/3 15:52
 * @deprecated 请使用 {@link LELog}
 */
@Deprecated
@Slf4j
public class LELogger {
    private static LELogger instance = new LELogger();

    private LELogger() {

    }

    public static LELogger getInstance() {
        return instance;
    }

    public void logWarn(String requestId, String uid, Throwable e, String warnMsg, Object... args) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("requestId:").append(requestId).append(",uid:").append(uid);
            if (warnMsg != null && args == null) {
                sb.append(",warnMsg:").append(warnMsg);
            } else if (warnMsg != null && args != null) {
                sb.append(",warnMsg:").append(String.format(warnMsg, args));
            }
            if (e != null) {
                log.warn(sb.toString(), e);
            } else {
                log.warn(sb.toString());
            }
        } catch (Throwable t) {
            log.error("构建日志出错：" + t.getMessage(), t);
        }
    }

    public void logWarn(Throwable e, String warnMsg, Object... args) {
        logWarn(ParameterThreadLocal.getRequestId(), ParameterThreadLocal.getUid(), e, warnMsg, args);
    }

    public void logWarn(String uid, Throwable e, String warnMsg, Object... args) {
        logWarn(ParameterThreadLocal.getRequestId(), uid, e, warnMsg, args);
    }

    public void logWarn(Throwable e, String warnMsg) {
        logWarn(e, warnMsg, null);
    }

    public void logWarn(String warnMsg) {
        logWarn(null, warnMsg, null);
    }

    public void logWarn(String warnMsg, Object... args) {
        logWarn(null, warnMsg, args);
    }

    private void logInfo(String requestId, String uid, String infoMsg, Object... args) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("requestId:").append(requestId);
            sb.append(",uid:").append(uid);
            if (infoMsg != null && args == null) {
                sb.append(",infoMsg:").append(infoMsg);
            } else if (infoMsg != null && args != null) {
                sb.append(",infoMsg:").append(String.format(infoMsg, args));
            }
            log.info(sb.toString());
        } catch (Throwable t) {
            log.error("构建日志出错：" + t.getMessage(), t);
        }
    }

    public void logInfo(String infoMsg) {
        logInfo(infoMsg, null);
    }

    public void logInfo(String infoMsg, Object... args) {
        logInfo(ParameterThreadLocal.getRequestId(), ParameterThreadLocal.getUid(), infoMsg, args);
    }

}
