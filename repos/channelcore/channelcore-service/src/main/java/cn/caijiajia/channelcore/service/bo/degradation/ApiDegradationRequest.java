package cn.caijiajia.channelcore.service.bo.degradation;

import cn.caijiajia.channelcore.facade.Request;
import lombok.Getter;
import lombok.Setter;

/**
 * @author wangtaotao
 */
@Getter
@Setter
public class ApiDegradationRequest implements Request {

    /**
     * 请求uri
     */
    private String requestUri;
    /**
     * 请求体格式
     */
    private String requestContextType;
    /**
     * 请求体
     */
    private String requestBody;
}