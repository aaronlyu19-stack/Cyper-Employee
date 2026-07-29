package cn.caijiajia.channelcore.difference.yqg.service;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.service.EncryptDecryptService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgConstants;
import cn.caijiajia.channelcore.difference.yqg.util.UnifiedOpenApiClient;
import cn.caijiajia.channelcore.difference.yqg.util.UnifiedRsaUtils;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.egressgateway.EgressgatewayFeignClient;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.google.common.collect.Maps;
import feign.Response;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/24
 */
@Slf4j
@Service
public class YqgNotifyService {

    @Autowired
    private EgressgatewayFeignClient egressgatewayFeignClient;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private EncryptDecryptService encryptDecryptService;


    /**
     * 渠道回调
     *
     * @param functionCode
     * @param appId
     * @param request
     * @return
     */
    public String notify(String egressAlias, String functionCode, String appId, String request) {
        final JSONObject channelParam = configsUtil.getChannelParam(SystemConstant.YQG_ROUTENAME);
        if (channelParam.containsKey(YqgConstants.USE_EGRESS)
                && Boolean.TRUE.equals(channelParam.get(YqgConstants.USE_EGRESS))) {
            return this.notifyEgress(egressAlias, functionCode, appId, request);
        }
        final Object notifyHost = channelParam.get(YqgConstants.NOTIFY_HOST);
        UnifiedOpenApiClient openApiClient = new UnifiedOpenApiClient(appId, Optional.ofNullable(notifyHost).map(Object::toString).orElse(null), this.getPrivateKey());
        return openApiClient.remoteCall(request, functionCode);
    }

    /**
     * 渠道回调
     *
     * @param egressAlias
     * @param appId
     * @param request
     * @return
     */
    public String notifyEgress(String egressAlias, String functionCode, String appId, String request) {
        log.info("notifyEgress request is {}", request);
        String signature = UnifiedRsaUtils.signWithPriKey(request, this.getPrivateKey());
        Map<String, String> httpHeaders = Maps.newHashMap();
        httpHeaders.put(YqgConstants.B_APP_ID, appId);
        httpHeaders.put(YqgConstants.B_SIGNATURE, signature);
        httpHeaders.put(YqgConstants.B_TIMESTAMP, String.valueOf(System.currentTimeMillis()));
        log.info("notifyEgress header signature is {}", signature);
        final Response response = egressgatewayFeignClient.doPost(egressAlias, functionCode, httpHeaders, JSON.parseObject(request, Feature.OrderedField));
        final String res = response.body().toString();
        log.warn("notifyEgress response {}" , res);
        return res;
    }

    /**
     * 渠道回调
     *
     * @param functionCode
     * @param appId
     * @param request
     * @return
     */
    public String downloadPic(String egressAlias, String functionCode, String appId, String request) {
        final JSONObject channelParam = configsUtil.getChannelParam(SystemConstant.YQG_ROUTENAME);
        if (channelParam.containsKey(YqgConstants.USE_EGRESS)
                && Boolean.TRUE.equals(channelParam.get(YqgConstants.USE_EGRESS))) {
            return this.downloadPicEgress(egressAlias, functionCode, appId, request);
        }
        final Object notifyHost = channelParam.get(YqgConstants.NOTIFY_HOST);
        UnifiedOpenApiClient openApiClient = new UnifiedOpenApiClient(appId, Optional.ofNullable(notifyHost).map(Object::toString).orElse(null), this.getPrivateKey());
        return openApiClient.remoteDownloadPic(request, functionCode);
    }

    /**
     * 渠道回调
     *
     * @param egressAlias
     * @param appId
     * @param request
     * @return
     */
    @SneakyThrows
    public String downloadPicEgress(String egressAlias, String functionCode, String appId, String request) {
        log.info("downloadPicEgress request is {}", request);
        String signature = UnifiedRsaUtils.signWithPriKey(request, this.getPrivateKey());
        Map<String, String> httpHeaders = Maps.newHashMap();
        httpHeaders.put(YqgConstants.B_APP_ID, appId);
        httpHeaders.put(YqgConstants.B_SIGNATURE, signature);
        httpHeaders.put(YqgConstants.B_TIMESTAMP, String.valueOf(System.currentTimeMillis()));
        log.info("downloadPicEgress header signature is {}", signature);
        final Response response = egressgatewayFeignClient.doPost(egressAlias, functionCode, httpHeaders, JSON.parseObject(request, Feature.OrderedField));
        String contentType = response.headers().get("Content-Type").stream().findFirst().orElse(null);
        if (org.springframework.http.MediaType.IMAGE_PNG_VALUE.equals(contentType)) {
            return Base64Utils.inputStream2Base64(response.body().asInputStream());
        }
        String res = response.body() != null ? response.body().toString() : null;
        log.warn("downloadPicEgress failed response {}" , res);
        throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);

    }

    /**
     * 获取配置公私钥
     *
     * @return
     */
    private String getPrivateKey() {
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = encryptDecryptService.loadEncryptDecryptConfig(SystemConstant.YQG_ROUTENAME, ParamTypeEnum.REQUEST.name());
        return encryptDecryptConfig.getInnerPrk();
    }

}
