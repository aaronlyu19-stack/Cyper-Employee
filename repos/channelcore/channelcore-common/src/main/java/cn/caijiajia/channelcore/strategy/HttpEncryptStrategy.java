package cn.caijiajia.channelcore.strategy;

import cn.caijiajia.channelcore.entity.config.KeyConfig;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import com.alibaba.fastjson.JSONObject;

/**
 * @author wangtaotao
 */
public interface HttpEncryptStrategy {

    /**
     * 对机构调用数禾的请求进行解密和验签
     * @param wrapper
     * @param keyConfig
     * @return
     * @throws Exception
     */
    RequestWrapper verifyAndDecRequest(RequestWrapper wrapper, KeyConfig keyConfig);

    /**
     * 数禾回调机构的请求进行加密和签名
     * @param wrapper
     * @param keyConfig
     * @return
     * @throws Exception
     */
    ResponseWrapper encAndSignResponse(ResponseWrapper wrapper, KeyConfig keyConfig);

    /**
     *  机构调数禾对请求参数进行加密和签名
     * @param wrapper
     *
     * @return
     * @throws Exception
     */
    JSONObject encAndSignRequest(RequestWrapper wrapper,KeyConfig keyConfig);

    /**
     * 机构对数禾回调的请求进行验签和解密
     * @param wrapper
     * @param keyConfig
     * @return
     * @throws Exception
     */
    ResponseWrapper verifyAndDecResponse(ResponseWrapper wrapper,KeyConfig keyConfig);
}
