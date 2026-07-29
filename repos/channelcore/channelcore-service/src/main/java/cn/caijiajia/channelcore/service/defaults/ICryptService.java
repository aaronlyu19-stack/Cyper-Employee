package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;

/**
 * <pre>
 * 通用加解密服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/22
 */
public interface ICryptService {

    /**
     * 请求解密
     *
     * @param partner     渠道
     * @param requestBody 请求体
     * @return
     */
    Request decrypt(String partner, String requestBody);

    /**
     * 响应加密
     *
     * @param partner  渠道
     * @param respBody 响应体
     * @return
     */
    Response encrypt(String partner, String respBody);

    /**
     * 通知请求加密
     *
     * @param partner 渠道
     * @param request 请求对象
     * @return
     */
    Request notificationEncrypt(String partner, Request request);

    /**
     * 通知响应解密
     *
     * @param partner        渠道
     * @param responseString 响应对象
     * @return
     */
    String notificationDecrypt(String partner, String responseString);
}
