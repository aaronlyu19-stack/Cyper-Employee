package cn.caijiajia.payment.innercommon.util;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.innercommon.util.bo.LiteLogPackage;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;

/**
 * 已优化的日志工具，入参规范：<br />
 * id: 通常使用 uid<br />
 * traceNo: 通常使用 requestId <br />
 *
 * @author limingliang
 */
public class LitePayLog {

    private final Logger log;

    private LitePayLog(Logger logger) {
        log = logger;
    }

    public static LitePayLog of(Logger logger) {
        return new LitePayLog(logger);
    }

    public void info(Object infoMsg) {
        info(null, infoMsg, getDefaultId(), getDefaultTraceNo());
    }

    public void info(Throwable e, Object infoMsg, String id, String traceNo) {
        LiteLogPackage logBo = LiteLogPackage.builder()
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

    private Logger getLogger() {
        return log;
    }
}
