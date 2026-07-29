package cn.caijiajia.lendengine.service.lend.v4.service.servicefuse;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.ExceptionMsgParser;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto.RpcExceptionMsgBody;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.ServiceFuseInfo;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * @author limingliang
 */
@Slf4j
public class HttpFuseUtils {

    private HttpFuseUtils() {
    }

    public static <T> T doPostWithFuse(Supplier<T> supplier, HttpFuseConfig httpFuseConfig) {
        return doPostWithFuse(supplier, httpFuseConfig, null)
                .getData();
    }

    public static <T> HttpFuseResp<T> doPostWithFuse(Supplier<T> supplier, HttpFuseConfig httpFuseConfig, Supplier<T> defaultSupplier) {
        if (!Boolean.TRUE.equals(httpFuseConfig.getFuseEnabled())) {
            return HttpFuseResp.success(supplier.get());
        }
        try {
            HttpClientThreadLocal.setConnectTimeout(httpFuseConfig.getConnectTimeout());
            HttpClientThreadLocal.setReadTimeout(httpFuseConfig.getReadTimeout());
            return HttpFuseResp.success(supplier.get());
        } catch (Exception e) {
            LELog.warn(log, e, () -> "向下游发起RPC请求发生异常");
            if (defaultSupplier == null) {
                throw e;
            }
            return HttpFuseResp.fuse(defaultSupplier.get(), e.getMessage());
        } finally {
            HttpClientThreadLocal.setConnectTimeout(null);
            HttpClientThreadLocal.setReadTimeout(null);
        }
    }

    public static ServiceFuseInfo buildFuseInfoNormal() {
        ServiceFuseInfo fuseInfo = new ServiceFuseInfo();
        fuseInfo.setResultType(ServiceFuseResultType.NORMAL);
        return fuseInfo;
    }

    public static ServiceFuseInfo buildFuseInfoExceptionDownGrade(Exception e) {
        ServiceFuseInfo fuseInfo = new ServiceFuseInfo();
        fuseInfo.setResultType(ServiceFuseResultType.DOWNGRADE);
        fuseInfo.setResultDesc(ExceptionMsgParser.parse(e)
                .map(RpcExceptionMsgBody::getParsedDesc)
                .orElse(e.getMessage()));
        return fuseInfo;
    }
}
