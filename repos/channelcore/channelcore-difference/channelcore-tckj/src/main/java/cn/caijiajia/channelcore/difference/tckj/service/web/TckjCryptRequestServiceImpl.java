package cn.caijiajia.channelcore.difference.tckj.service.web;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjRequestWrapper;
import cn.caijiajia.channelcore.difference.tckj.exception.EncryptException;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.difference.tckj.common.http.RSAStrategy;
import cn.caijiajia.channelcore.difference.tckj.config.KeyConfig;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.difference.http.ICryptRequestService;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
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
 * 58同城出参加密处理服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Slf4j
@Service
public class TckjCryptRequestServiceImpl implements ICryptRequestService, CryptServiceUtils {

    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    @Value("${system.private_key}")
    private String systemPrivateKey;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return SystemChannel.TCKJ.getChannel();
    }

    @Override
    public String decrypt(String requestBody) {
        TckjRequestWrapper tckjRequestWrapper = JSONUtil.toBean(requestBody, TckjRequestWrapper.class);
        tckjRequestWrapper = (TckjRequestWrapper) this.decrypt(tckjRequestWrapper);
        return tckjRequestWrapper.getParams();
    }

    @Override
    public String encrypt(String respBody) {
        log.info("58同城响应明文: {}", respBody);
        TckjResponseWrapper responseWrapper = JSONUtil.toBean(respBody, TckjResponseWrapper.class);
        Response response = this.encrypt(responseWrapper);
        return JSONUtil.toJsonStr(response);
    }

    @Override
    public Response encrypt(Response response) {
        if (systemGroup == null || !systemGroup.containsKey(SystemChannel.TCKJ.getChannel())) {
            throw new EncryptException("partner:" + SystemChannel.TCKJ.getChannel() + ",关联不到公钥.");
        }
        TckjResponseWrapper responseWrapper = (TckjResponseWrapper) response;
        String publicKey = systemGroup.get(SystemChannel.TCKJ.getChannel());
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setStrategy(1);
        keyConfig.setPublicKey(publicKey);
        keyConfig.setPrivateKey(systemPrivateKey);
        return RSAStrategy.getInstance().encAndSignResponse(responseWrapper, keyConfig);
    }

    @Override
    public Request decrypt(Request request) {
        if (systemGroup == null || !systemGroup.containsKey(SystemChannel.TCKJ.getChannel())) {
            throw new EncryptException("partner:" + SystemChannel.TCKJ.getChannel() + ",关联不到公钥.");
        }
        TckjRequestWrapper tckjRequestWrapper = (TckjRequestWrapper) request;
        String publicKey = systemGroup.get(SystemChannel.TCKJ.getChannel());
        KeyConfig keyConfig1 = new KeyConfig();
        keyConfig1.setPrivateKey(systemPrivateKey);
        keyConfig1.setPublicKey(publicKey);
        tckjRequestWrapper = RSAStrategy.getInstance().verifyAndDecRequest(tckjRequestWrapper, keyConfig1);
        // openId处理
        String params = tckjRequestWrapper.getParams();
        if (StringUtils.isNotBlank(params)) {
            JSONObject paramsObj = JSONUtil.parseObj(params);
            paramsObj.putOpt(CommonConsts.OPEN_ID_PARAM, tckjRequestWrapper.getUid());
            params = JSONUtil.toJsonStr(paramsObj);
            tckjRequestWrapper.setParams(params);
        }
        HttpReqContextLocal.get().refreshRequest(tckjRequestWrapper);
        return tckjRequestWrapper;
    }

    @Override
    public Request notificationEncrypt(String channel, Request request) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(channel);
        ChannelBaseConfig channelBaseConfig = channelConfig.getChannelBaseConfig();
        TckjRequestWrapper tckjRequestWrapper = new TckjRequestWrapper();
        tckjRequestWrapper.setAppId(channelBaseConfig.getAppId());
        tckjRequestWrapper.setProductId(channelBaseConfig.getProductId());
        tckjRequestWrapper.set_t(System.currentTimeMillis());
        tckjRequestWrapper.setParams(JSONUtil.toJsonStr(request));
        if (systemGroup == null || !systemGroup.containsKey(SystemChannel.TCKJ.getChannel())) {
            throw new EncryptException("partner:" + SystemChannel.TCKJ.getChannel() + ",关联不到公钥.");
        }
        String publicKey = systemGroup.get(SystemChannel.TCKJ.getChannel());
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setStrategy(1);
        keyConfig.setPublicKey(publicKey);
        keyConfig.setPrivateKey(systemPrivateKey);
        com.alibaba.fastjson.JSONObject jsonObject = RSAStrategy.getInstance().encAndSignRequest(tckjRequestWrapper, keyConfig);
        return jsonObject.toJavaObject(TckjRequestWrapper.class) ;
    }

    @Override
    public String notificationDecrypt(String channel, String responseString) {
        TckjResponseWrapper responseWrapper = JSONUtil.toBean(responseString, TckjResponseWrapper.class);
        if (systemGroup == null || !systemGroup.containsKey(SystemChannel.TCKJ.getChannel())) {
            throw new EncryptException("partner:" + SystemChannel.TCKJ.getChannel() + ",关联不到公钥.");
        }
        String publicKey = systemGroup.get(SystemChannel.TCKJ.getChannel());
        KeyConfig keyConfig1 = new KeyConfig();
        keyConfig1.setPrivateKey(systemPrivateKey);
        keyConfig1.setPublicKey(publicKey);
        TckjResponseWrapper tckjResponseWrapper = RSAStrategy.getInstance().verifyAndDecResponse(responseWrapper, keyConfig1);
        return tckjResponseWrapper.getData();
    }

    @Override
    public String setGrouplingValue() {
        return SystemChannel.TCKJ.getChannel();
    }
}
