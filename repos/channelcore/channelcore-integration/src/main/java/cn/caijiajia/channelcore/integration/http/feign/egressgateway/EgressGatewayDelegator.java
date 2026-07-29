package cn.caijiajia.channelcore.integration.http.feign.egressgateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * <pre>
 * 调用egressgateway应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/9
 */
@Slf4j
@Component("apiEgressGatewayDelegator")
public class EgressGatewayDelegator {

    @Autowired
    private EgressgatewayFeignClient egressgatewayFeignClient;

    /**
     * post请求
     *
     * @param egressAlias 出口网关别名
     * @param path        请求地址
     * @param headers     请求头
     * @param body        请求体
     * @return String
     */
    public String post(String egressAlias, String path, Map<String, String> headers, Object body) {
        return egressgatewayFeignClient.post(egressAlias, path, headers, body);
    }
}
