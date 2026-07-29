package cn.caijiajia.channelcore.difference.fql.service.web;

import cn.caijiajia.channelcore.difference.fql.constants.FqlConstants;
import cn.caijiajia.channelcore.difference.fql.constants.ResCode;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.FqlCallbackRequestWrapper;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.FqlRequestWrapper;
import cn.caijiajia.channelcore.difference.fql.exception.FqlBizException;
import cn.caijiajia.channelcore.difference.fql.util.FqlSignatureUtil;
import cn.caijiajia.channelcore.difference.fql.util.NameTransUtil;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.EncryptException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.defaults.impl.DefaultCryptServiceImpl;
import cn.caijiajia.channelcore.service.difference.http.ICryptRequestService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Objects;


/**
 * <pre>
 * 爱奇艺小芽贷出参加密处理服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Slf4j
@Service
public class FqlCryptRequestServiceImpl implements ICryptRequestService, CryptServiceUtils {

    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private FqlResponseService responseService;

    @Override
    public String channel() {
        return SystemChannel.FQL.getChannel();
    }

    /**
     * 请求解密
     *
     * @param requestBody
     * @return
     */
    @Override
    public String decrypt(String requestBody) {
        try {

            if (systemGroup == null || !systemGroup.containsKey(SystemChannel.FQL.getChannel())) {
                throw new EncryptException("partner:" + SystemChannel.FQL.getChannel() + ",关联不到密钥.");
            }
            String partnerKey = systemGroup.get(SystemChannel.FQL.getChannel());

            FqlRequestWrapper requestWrapper = JSONUtil.toBean(requestBody, FqlRequestWrapper.class);
            Map<String, String> paramsMap = JSON.parseObject(JSON.toJSONString(requestWrapper), new TypeReference<Map<String, String>>() {
            });
            paramsMap.remove("sign");
            if (!FqlSignatureUtil.verify(requestWrapper.getSign(), FqlSignatureUtil.convertMap2String(paramsMap), partnerKey)) {
                log.info("验签失败，partnerId:" + requestWrapper.getPartner_id());
                throw new FqlBizException("验签失败, sign: " + requestWrapper.getSign() + ", data: " + requestWrapper.getParams());
            }
            log.info("验签成功:" + requestWrapper.getPartner_id());
            String decryptStr = FqlSignatureUtil.decrypt(requestWrapper.getParams(), partnerKey);
            log.info("业务参数解密转成map:" + decryptStr);
            assert decryptStr != null;
            Map<String, String> apiParamsMap = FqlSignatureUtil.convertString2Map(decryptStr);
            apiParamsMap.put(FqlConstants.BIZ_REQUEST_METHOD, requestWrapper.getMethod());

            requestWrapper.setParams(decryptStr);
            HttpReqContextLocal.get().refreshRequest(requestWrapper);
            HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_PARTNER, requestWrapper.getPartner_id());
            JSONObject paramsJson = JSON.parseObject(JSON.toJSONString(apiParamsMap));
            // 下划线转驼峰
            return NameTransUtil.humpName(paramsJson).toJSONString();
        } catch (Exception e) {
            log.error("fql decrypt error", e);
            throw new TerminationException(e, responseService.buildResponse(ResCode.FAIL, e.getMessage()));
        }
    }

    @Override
    public String encrypt(String respBody) {
        String toJsonStr = JSONUtil.toJsonStr(respBody);
        return NameTransUtil.snakeName(JSON.parseObject(toJsonStr)).toJSONString();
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
            if (systemGroup == null || !systemGroup.containsKey(SystemChannel.FQL.getChannel())) {
                throw new EncryptException("partner:" + SystemChannel.FQL.getChannel() + ",关联不到密钥.");
            }
            String partnerKey = systemGroup.get(SystemChannel.FQL.getChannel());

            ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(channel);
            if (Objects.isNull(channelConfig) ||
                    Objects.isNull(channelConfig.getChannelBaseConfig()) &&
                            StringUtils.isBlank(channelConfig.getChannelBaseConfig().getAppId())) {
                throw new FqlBizException("appId is null");
            }
            String partner = channelConfig.getChannelBaseConfig().getAppId();
            if (HttpReqContextLocal.getArgs().containsKey(FqlConstants.BIZ_REQUEST_PARTNER)) {
                partner = (String) HttpReqContextLocal.getArgs().get(FqlConstants.BIZ_REQUEST_PARTNER);
            }
            JSONObject requestJson = JSON.parseObject(JSON.toJSONString(request));
            //1.业务参数字段驼峰转下划线处理
            JSONObject snakeNameParams = NameTransUtil.snakeName(requestJson);
            // 参数加密
            Map<String, String> apiRequestMap = JSON.parseObject(snakeNameParams.toJSONString(), new TypeReference<Map<String, String>>() {
            });
            String paramsString = FqlSignatureUtil.convertMap2String(apiRequestMap);
            String paramsEncrypt = FqlSignatureUtil.encrypt(paramsString, partnerKey);
            PreconditionUtil.checkArgument(HttpReqContextLocal.getArgs().containsKey(FqlConstants.BIZ_REQUEST_METHOD), () -> new ServiceException("method is null"));
            String method = (String) HttpReqContextLocal.getArgs().get(FqlConstants.BIZ_REQUEST_METHOD);
            FqlRequestWrapper requestWrapper = FqlRequestWrapper.builder()
                    .partner_id(partner)
                    .method(method)
                    .params(paramsEncrypt)
                    .timestamp(String.valueOf(new Date().getTime()))
                    .build();
            //参数加签
            Map<String, String> requestMap = JSON.parseObject(JSON.toJSONString(requestWrapper), new TypeReference<Map<String, String>>() {
            });
            String requestString = FqlSignatureUtil.convertMap2String(requestMap);
            String sign = FqlSignatureUtil.sign(requestString, partnerKey);
            requestWrapper.setSign(sign);
            return FqlCallbackRequestWrapper.builder().data(requestWrapper).build();
        } catch (Exception e) {
            log.error("fql notificationEncrypt error", e);
            throw new TerminationException(e, responseService.buildResponse(ResCode.FAIL, e.getMessage()));
        }
    }

    @Override
    public String notificationDecrypt(String channel, String responseString) {
        String toJsonStr = JSONUtil.toJsonStr(responseString);
        return NameTransUtil.humpName(JSON.parseObject(toJsonStr)).toJSONString();
    }

    @Override
    public String setGrouplingValue() {
        return SystemChannel.FQL.getChannel();
    }

}
