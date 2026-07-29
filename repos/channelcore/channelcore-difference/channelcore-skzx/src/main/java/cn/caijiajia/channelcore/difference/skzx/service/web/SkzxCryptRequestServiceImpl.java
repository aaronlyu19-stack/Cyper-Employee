package cn.caijiajia.channelcore.difference.skzx.service.web;

import cn.caijiajia.channelcore.difference.skzx.constants.ResCode;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.crypt.config.RsaEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.exception.SkzxBizException;
import cn.caijiajia.channelcore.difference.skzx.crypt.util.CryptUtil;
import cn.caijiajia.channelcore.difference.skzx.crypt.vo.SignAndData;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxRequestWrapper;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.EncryptException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.difference.http.ICryptRequestService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * <pre>
 * 360数科智信出参加密处理服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Slf4j
@Service
public class SkzxCryptRequestServiceImpl implements ICryptRequestService, CryptServiceUtils {

    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    @Value("${system.private_key}")
    private String systemPrivateKey;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private SkzxResponseService skzxResponseService;

    @Override
    public String channel() {
        return SystemChannel.SKZX.getChannel();
    }

    @Override
    public String decrypt(String requestBody) {
        try {
            RsaEncryptConfig config = this.getRsaEncryptConfig();
            SkzxRequestWrapper skzxRequestWrapper = JSONUtil.toBean(requestBody, SkzxRequestWrapper.class);
            String bizRequestBody = CryptUtil.checkSignAndDecrypt(skzxRequestWrapper, config);
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(bizRequestBody) && JSONUtil.isJson(bizRequestBody), () -> new SkzxBizException("bizRequestBody is error"));
            SkzxBizRequest skzxBizRequest = JSONUtil.toBean(bizRequestBody, SkzxBizRequest.class);
            String input = skzxBizRequest.getInput();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(input) && JSONUtil.isJson(input), () -> new SkzxBizException("input is error"));
            JSONObject param = JSONObject.parseObject(input);
            param.put(SkzxConstants.BIZ_REQUEST_METHOD, skzxRequestWrapper.getMethod());
            param.put(SkzxConstants.BIZ_REQUEST_PARTNER, skzxRequestWrapper.getPartner());
            skzxRequestWrapper.setData(bizRequestBody);
            HttpReqContextLocal.get().refreshRequest(skzxRequestWrapper);
            HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_PARTNER, skzxRequestWrapper.getPartner());
            return param.toJSONString();
        } catch (Exception e) {
            log.error("SKZX decrypt error", e);
            throw new TerminationException(e, skzxResponseService.buildResponse(ResCode.BIZ_ERROR, "decrypt error"));
        }
    }

    @Override
    public String encrypt(String respBody) {
        try {
            log.info("360数禾智信响应明文: {}", respBody);
            RsaEncryptConfig config = this.getRsaEncryptConfig();
            SkzxResponseWrapper responseWrapper = JSONUtil.toBean(respBody, SkzxResponseWrapper.class);
            String data = responseWrapper.getData();
            if (StringUtils.isNotBlank(data) && JSONUtil.isJson(data)) {
                SkzxBizResponse skzxBizResponse = JSONUtil.toBean(data, SkzxBizResponse.class);
                String output = skzxBizResponse.getOutput();
                if (StringUtils.isNotBlank(output)) {
                    SignAndData signAndData = CryptUtil.signAndEncryptResponse(config, skzxBizResponse, Indicator.Y.name().equals(responseWrapper.getEncFlag()), responseWrapper.getEncType(), Indicator.Y.name().equals(responseWrapper.getCmp()));
                    if (Indicator.Y.name().equals(responseWrapper.getEncFlag())) {
                        responseWrapper.setEncKey(signAndData.getEncKey());
                    }
                    responseWrapper.setData(signAndData.getData());
                    responseWrapper.setSign(signAndData.getSign());
                }
            }
            return JSONUtil.toJsonStr(responseWrapper);
        } catch (Exception e) {
            log.error("SKZX encrypt error", e);
            throw new TerminationException(e, skzxResponseService.buildResponse(ResCode.BIZ_ERROR, "encrypt error"));
        }
    }

    @Override
    public Response encrypt(Response response) {
        return null;
    }

    @Override
    public Request decrypt(Request request) {
        return null;
    }

    @Override
    public Request notificationEncrypt(String channel, Request request) {
        try {
            JSONObject channelParam = configsUtil.getChannelParam(channel);
            PreconditionUtil.checkArgument(channelParam != null && channelParam.containsKey("appId"), () -> new SkzxBizException("appId is null"));
            String partner = channelParam.getString("appId");
            if (HttpReqContextLocal.getArgs().containsKey(SkzxConstants.BIZ_REQUEST_PARTNER)) {
                partner = (String) HttpReqContextLocal.getArgs().get(SkzxConstants.BIZ_REQUEST_PARTNER);
            }
            HttpReqContextLocal.creation();
            PreconditionUtil.checkArgument(HttpReqContextLocal.getArgs().containsKey(SkzxConstants.BIZ_REQUEST_METHOD), () -> new ServiceException("method is null"));
            String method = (String) HttpReqContextLocal.getArgs().get(SkzxConstants.BIZ_REQUEST_METHOD);
            RsaEncryptConfig config = this.getRsaEncryptConfig();
            SkzxBizRequest skzxBizRequest = skzxResponseService.buildBizRequest(partner, JSONUtil.toJsonStr(request));
            SkzxRequestWrapper skzxRequestWrapper = skzxResponseService.buildRequestWrapper(method, partner);
            SignAndData signAndData = CryptUtil.signAndEncryptRequest(config, skzxBizRequest, Indicator.Y.name().equals(skzxRequestWrapper.getEncFlag()), skzxRequestWrapper.getEncType(), Indicator.Y.name().equals(skzxRequestWrapper.getCmp()));
            skzxRequestWrapper.setEncKey(signAndData.getEncKey());
            skzxRequestWrapper.setData(signAndData.getData());
            skzxRequestWrapper.setSign(signAndData.getSign());
            return skzxRequestWrapper;
        } catch (Exception e) {
            log.error("SKZX notificationEncrypt error", e);
            throw e;
        }
    }

    @Override
    public String notificationDecrypt(String channel, String responseString) {
        try {
            RsaEncryptConfig config = this.getRsaEncryptConfig();
            SkzxResponseWrapper responseWrapper = JSONUtil.toBean(responseString, SkzxResponseWrapper.class);
            return CryptUtil.checkSignAndDecrypt(responseWrapper, config);
        } catch (Exception e) {
            log.error("SKZX notificationDecrypt error", e);
            throw e;
        }
    }

    @Override
    public String setGrouplingValue() {
        return SystemChannel.SKZX.getChannel();
    }

    private RsaEncryptConfig getRsaEncryptConfig() {
        if (systemGroup == null || !systemGroup.containsKey(SystemChannel.SKZX.getChannel())) {
            throw new SkzxBizException("partner:" + SystemChannel.SKZX.getChannel() + ",关联不到公钥.");
        }
        String publicKey = systemGroup.get(SystemChannel.SKZX.getChannel());
        return new RsaEncryptConfig.Builder()
                .identifier(SystemChannel.SKZX.getChannel().toLowerCase())
                .privateKey(systemPrivateKey)
                .partnerPublicKey(publicKey)
                .build();
    }
}
