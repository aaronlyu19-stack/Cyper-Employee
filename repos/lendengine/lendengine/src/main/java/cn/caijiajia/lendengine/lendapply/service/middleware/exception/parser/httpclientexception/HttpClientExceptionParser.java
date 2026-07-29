package cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.httpclientexception;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.util.LendDescUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto.RpcExceptionMsgBody;
import com.alibaba.fastjson.JSON;
import com.google.common.annotations.VisibleForTesting;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
public class HttpClientExceptionParser {

    private static final Pattern PORT_PATTERN = Pattern.compile(":\\d+/");

    private HttpClientExceptionParser() {
    }

    public static RpcExceptionMsgBody createOfHttpClientException(HttpClientException e) {
        String errorMessage = e.getMessage();
        RpcExceptionMsgBody rpcExceptionMsgBody = createOfHttpClientException(errorMessage);
        if (rpcExceptionMsgBody == null) {
            return null;
        }
        return rpcExceptionMsgBody;
    }

    public static RpcExceptionMsgBody createOfHttpClientException(String errorMessage) {
        if (StringUtils.startsWith(errorMessage, LendDescUtils.rpcPrefix())) {
            return buildRpcExceptionMsgBodyFromParsedDesc(errorMessage);
        }
        if (!StringUtils.startsWith(errorMessage, "{")) {
            return null;
        }
        RpcExceptionMsgBody rpcExceptionMsgBody = JSON.parseObject(errorMessage, RpcExceptionMsgBody.class);
        if (rpcExceptionMsgBody == null || rpcExceptionMsgBody.getHttpOutUrl() == null) {
            return null;
        }
        parseDesc(rpcExceptionMsgBody);
        return rpcExceptionMsgBody;
    }


    private static RpcExceptionMsgBody buildRpcExceptionMsgBodyFromParsedDesc(String errorMessage) {
        String[] arr = StringUtils.splitByWholeSeparator(StringUtils.removeStart(errorMessage, LendDescUtils.rpcPrefix()), "---");
        if (ArrayUtils.getLength(arr) != 2) {
            return null;
        }
        return RpcExceptionMsgBody.builder()
                .httpOutUrl(StringUtils.trimToEmpty(arr[0]))
                .message(StringUtils.trimToEmpty(arr[1]))
                .parsedDesc(errorMessage)
                .build();

    }

    @VisibleForTesting
    static void parseDesc(RpcExceptionMsgBody rpcExceptionMsgBody) {
        String message = HttpClientExceptionRawMessageParser.parseMessage(rpcExceptionMsgBody.getMessage());
        String serviceApi = parseUrlForServiceApi(rpcExceptionMsgBody.getHttpOutUrl());
        String parsedDesc = solveParsedDesc(message, serviceApi);
        parsedDesc = StringUtils.left(parsedDesc, 150);
        rpcExceptionMsgBody.setParsedDesc(LendDescUtils.rpcPrefix() + parsedDesc);
    }

    private static String solveParsedDesc(String message, String serviceApi) {
        if (StringUtils.isBlank(serviceApi) && StringUtils.isBlank(message)) {
            return "API --- 无异常描述";
        }
        if (StringUtils.isBlank(serviceApi)) {
            return "API --- " + message;
        }
        if (StringUtils.isBlank(message)) {
            return serviceApi + " --- " + "无异常描述";
        }
        return serviceApi + " --- " + message;
    }

    private static String parseUrlForServiceApi(String httpOutUrl) {
        if (StringUtils.isBlank(httpOutUrl)) {
            return Strings.EMPTY;
        }
        String[] arr = calcRawPathArr(httpOutUrl);
        if (ArrayUtils.isEmpty(arr)) {
            return Strings.EMPTY;
        }
        List<String> rawServiceApiPathList = Arrays.stream(arr).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(rawServiceApiPathList)) {
            return Strings.EMPTY;
        }
        String matchedApi = HttpClientExceptionSpecialApiDetector.detect(rawServiceApiPathList);
        if (matchedApi != null) {
            return matchedApi;
        }
        return String.join("|", rawServiceApiPathList);
    }

    private static String[] calcRawPathArr(String httpOutUrl) {
        String serviceApi = splitForPort(httpOutUrl);
        if (StringUtils.isBlank(serviceApi)) {
            serviceApi = StringUtils.removeStart(httpOutUrl, "http://");
        } else {
            serviceApi = splitForParam(serviceApi);
        }
        return StringUtils.split(serviceApi, "/");
    }

    private static String splitForParam(String httpOutUrl) {
        return StringUtils.split(httpOutUrl, "?")[0];
    }

    @Nullable
    private static String splitForPort(String httpOutUrl) {
        String[] urlArr = PORT_PATTERN.split(httpOutUrl, 2);
        if (ArrayUtils.getLength(urlArr) != 2) {
            return null;
        }
        return urlArr[1];
    }
}
