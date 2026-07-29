package cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.httpclientexception.HttpClientExceptionParser;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto.RpcExceptionMsgBody;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * 调用RPC接口异常解析器，此类异常往往以 {@link HttpClientException} 方式抛出
 *
 * @author limingliang
 */
@Slf4j
public class ExceptionMsgParser {

    private ExceptionMsgParser() {
    }

    public static Optional<RpcExceptionMsgBody> parse(Throwable e) {
        if (e instanceof HttpClientException) {
            return httpClientExceptionParse((HttpClientException) e);
        }
        if (e instanceof CjjException) {
            return httpClientExceptionMsgParse(e.getMessage());
        }
        return Optional.empty();
    }

    public static Optional<RpcExceptionMsgBody> httpClientExceptionMsgParse(String errorMsg) {
        try {
            return Optional.ofNullable(HttpClientExceptionParser.createOfHttpClientException(errorMsg));
        } catch (Exception ex) {
            LELog.warn(log, ex, () -> "HttpClientException异常解析失败");
            return Optional.empty();
        }
    }

    private static Optional<RpcExceptionMsgBody> httpClientExceptionParse(HttpClientException e) {
        try {
            return Optional.ofNullable(HttpClientExceptionParser.createOfHttpClientException(e));
        } catch (Exception ex) {
            LELog.warn(log, ex, () -> "HttpClientException异常解析失败");
            return Optional.empty();
        }
    }
}
