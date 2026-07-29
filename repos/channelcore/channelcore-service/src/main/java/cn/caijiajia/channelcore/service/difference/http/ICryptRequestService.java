package cn.caijiajia.channelcore.service.difference.http;

import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

/**
 * <pre>
 * 渠道请求加解密服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/25
 */
public interface ICryptRequestService extends BaseRestFulService {

    /**
     * 入参解密处理
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.CRYPT_REQUEST.getServiceId();
    }

    /**
     * 请求解密
     *
     * @param requestBody
     * @return
     */
    String decrypt(String requestBody);

    /**
     * 响应加密
     *
     * @param respBody
     * @return
     */
    String encrypt(String respBody);

}
