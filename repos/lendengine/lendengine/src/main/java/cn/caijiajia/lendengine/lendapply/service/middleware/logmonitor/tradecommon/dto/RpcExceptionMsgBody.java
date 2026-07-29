package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto;

import cn.caijiajia.framework.exceptions.HttpClientException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 格式可参见源码：{@link HttpClientException#getMessage(java.lang.String, cn.caijiajia.framework.global.ErrorResponse, java.lang.String)}
 *
 * @author limingliang
 */
@SuppressWarnings("JavadocReference")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RpcExceptionMsgBody {

    private String httpOutUrl;

    private String message;

    /**
     * 解析后生成的描述信息，需要具备较好的可读性
     */
    private String parsedDesc;
}
