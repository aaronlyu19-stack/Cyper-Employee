package cn.caijiajia.channelcore.difference.tckj.common.http;

import cn.caijiajia.channelcore.difference.tckj.config.KeyConfig;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjRequestWrapper;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import com.alibaba.fastjson.JSONObject;

/**
 * http加解密策略
 *
 * @author wangtaotao
 */
public interface HttpEncryptStrategy {
    /**
     * 58调机构对请求参数进行加密和签名
     *
     * @param wrapper
     * @return
     * @throws Exception
     */
    JSONObject encAndSignRequest(TckjRequestWrapper wrapper, KeyConfig keyConfig);

    /**
     * 对机构调用58的请求进行解密和验签
     *
     * @param wrapper
     * @param keyConfig
     * @return
     * @throws Exception
     */
    TckjRequestWrapper verifyAndDecRequest(TckjRequestWrapper wrapper, KeyConfig keyConfig);

    /**
     * 对机构调用58的响应进行加密和签名
     *
     * @param wrapper
     * @param keyConfig
     * @return
     * @throws Exception
     */
    TckjResponseWrapper encAndSignResponse(TckjResponseWrapper wrapper, KeyConfig keyConfig);

    /**
     * 对58调用结构的响应进行验签和解密
     *
     * @param wrapper
     * @param keyConfig
     * @return
     * @throws Exception
     */
    TckjResponseWrapper verifyAndDecResponse(TckjResponseWrapper wrapper, KeyConfig keyConfig);
}
