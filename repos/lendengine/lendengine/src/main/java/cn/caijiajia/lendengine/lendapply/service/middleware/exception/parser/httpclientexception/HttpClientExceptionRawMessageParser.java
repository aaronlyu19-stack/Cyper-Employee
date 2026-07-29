package cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.httpclientexception;

import org.apache.commons.lang3.StringUtils;

/**
 * @author limingliang
 */
public class HttpClientExceptionRawMessageParser {

    private HttpClientExceptionRawMessageParser() {
    }

    /**
     * 特殊解析规则：
     * 非 CjjException 时，设计特殊的解析规则：
     * 例如：根节点出错%、路由版本不存在
     */
    public static String parseMessage(String message) {
        if (StringUtils.startsWith(message, "根节点出错")) {
            return "根节点出错";
        }
        return StringUtils.trimToNull(message);
    }
}
