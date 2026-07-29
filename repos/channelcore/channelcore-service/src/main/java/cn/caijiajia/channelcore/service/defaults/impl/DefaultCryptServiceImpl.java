package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.KeyConfig;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.exception.EncryptException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.defaults.ICryptService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.strategy.RSAStrategy;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * <pre>
 * 通用加解密服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/22
 */
@Slf4j
@Service
public class DefaultCryptServiceImpl implements ICryptService {

    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    @Value("${system.private_key}")
    private String systemPrivateKey;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public RequestWrapper decrypt(String partner, String requestBody) {
        RequestWrapper requestWrapper = JSONUtil.toBean(requestBody, RequestWrapper.class);
        KeyConfig keyConfig = getKeyConfig(partner);
        requestWrapper = RSAStrategy.getInstance().verifyAndDecRequest(requestWrapper, keyConfig);
        // openId处理
        String params = requestWrapper.getBizContent();
        if (StringUtils.isNotBlank(params) && StringUtils.isNotBlank(requestWrapper.getUserId())) {
            JSONObject paramsObj = JSONUtil.parseObj(params);
            paramsObj.putOpt(CommonConsts.OPEN_ID_PARAM, requestWrapper.getUserId());
            params = JSONUtil.toJsonStr(paramsObj);
            requestWrapper.setBizContent(params);
        }
        HttpReqContextLocal.get().refreshRequest(requestWrapper);
        return requestWrapper;
    }


    @Override
    public ResponseWrapper encrypt(String partner, String respBody) {
        ResponseWrapper responseWrapper = JSONUtil.toBean(respBody, ResponseWrapper.class);
        KeyConfig keyConfig = getKeyConfig(partner);
        return RSAStrategy.getInstance().encAndSignResponse(responseWrapper, keyConfig);
    }

    @Override
    public Request notificationEncrypt(String partner, Request request) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(partner);
        ChannelBaseConfig channelBaseConfig = channelConfig.getChannelBaseConfig();
        RequestWrapper requestWrapper = new RequestWrapper();
        requestWrapper.setRequestNo(UuidUtil.randomUUID());
        requestWrapper.setRequestTime(System.currentTimeMillis());
        requestWrapper.setPartner(partner);
        requestWrapper.setProductId(channelBaseConfig.getProductId());
        requestWrapper.setBizContent(JSONUtil.toJsonStr(request));
        KeyConfig keyConfig = getKeyConfig(partner);
        com.alibaba.fastjson.JSONObject jsonObject = RSAStrategy.getInstance().encAndSignRequest(requestWrapper, keyConfig);
        return jsonObject.toJavaObject(RequestWrapper.class);
    }

    @Override
    public String notificationDecrypt(String partner, String responseString) {
        ResponseWrapper responseWrapper = JSONUtil.toBean(responseString, ResponseWrapper.class);
        KeyConfig keyConfig = getKeyConfig(partner);
        responseWrapper = RSAStrategy.getInstance().verifyAndDecResponse(responseWrapper, keyConfig);
        return responseWrapper.getBizContent();
    }

    private KeyConfig getKeyConfig(String partner) {
        if (systemGroup == null || !systemGroup.containsKey(partner)) {
            throw new EncryptException("partner:" + partner + ",关联不到公钥.");
        }
        String publicKey = systemGroup.get(partner);
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setPrivateKey(systemPrivateKey);
        keyConfig.setPublicKey(publicKey);
        return keyConfig;
    }
}
