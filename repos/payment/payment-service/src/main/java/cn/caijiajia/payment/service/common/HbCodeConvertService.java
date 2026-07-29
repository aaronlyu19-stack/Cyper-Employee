package cn.caijiajia.payment.service.common;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.RespMessageMappingHBCodeConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 屏蔽渠道方code码差异转换成payment code码
 *
 * @author GengZhuozhuo
 * @date 2021-02-22
 */
@Service
@Slf4j
public class HbCodeConvertService {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private ConfClient confClient;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    //渠道方扣款返回message转hbCode时的埋点key
    private static final String REPAY_HB_CODE_METRIC_BIZ_KEY = "repay_hb_code_mapping";

    private static final String HB_MSG_CONVERT_LIST = "msgConvertList";
    private static final String HB_MSG_CODE_MAPPING_KEY = "repayHbMsgCodeMapping";
    private static final String HB_REPLACE = "replace";
    private static final String HB_MATCH_REGEX = "matchRegex";
    private static final String METRIC_UID = "uid";
    private static final String METRIC_BIZ_SERIAL = "bizSerial";
    private static final String METRIC_CHANNEL = "channel";
    private static final String METRIC_MESSAGE = "message";
    private static final String METRIC_ERROR = "error";
    private static final String METRIC_EMPTY_MSG = "empty msg";
    private static final String METRIC_EMPTY_MAPPING = "none mapping";

    private Cache<String, JSONObject> keys = CacheBuilder.newBuilder().maximumSize(1).expireAfterWrite(60 * 5, TimeUnit.SECONDS).build();

    public Integer getHbCodeByThirdPartyMessage(TransResultStatus resultStatus,String thirdPartyMessage, String uid, String bizSerial, String channel){
        if(TransResultStatus.SUCCESS.equals(resultStatus)){
            return PaymentConstants.USER_PAY_SUCCESS_HB_CODE;
        }
        if(PayUtils.isUnknownStatus(resultStatus)){
            return PaymentConstants.USER_PAY_UNKNOWN_HB_CODE;
        }
        JSONObject bizObject = new JSONObject();
        bizObject.put(METRIC_UID,uid);
        bizObject.put(METRIC_BIZ_SERIAL,bizSerial);
        bizObject.put(METRIC_CHANNEL,channel);
        bizObject.put(METRIC_MESSAGE,thirdPartyMessage);
        JSONObject mappingConfigJson = getMappingConfigDefaultIfCacheNull(bizObject);
        if(mappingConfigJson == null){
            return null;
        }
        if(StringUtils.isBlank(thirdPartyMessage)){
            if (configSmartFunctions.isSwitchOn(FunSwitchCode.REPAY_MESSAGE_HB_CODE_METRIC_SWITCH)) {
                bizObject.put(METRIC_ERROR, METRIC_EMPTY_MSG);
                MetricsLogger.logJson(REPAY_HB_CODE_METRIC_BIZ_KEY,bizObject);
            }
            return PaymentConstants.USER_PAY_DEF_HB_CODE;
        }
        for(Object obj : mappingConfigJson.getJSONArray(HB_MSG_CONVERT_LIST).toArray()){
            JSONObject jsonObject = (JSONObject) obj;
            Pattern compile = Pattern.compile(jsonObject.getString(HB_MATCH_REGEX));
            Matcher matcher = compile.matcher(thirdPartyMessage);
            if(matcher.find() && StringUtils.isNotBlank(jsonObject.getString(HB_REPLACE))){
                thirdPartyMessage = jsonObject.getString(HB_REPLACE);
                break;
            }
        }
        Integer hbCode = mappingConfigJson.getInteger(thirdPartyMessage);
        if(hbCode == null){
            bizObject.put(METRIC_ERROR, METRIC_EMPTY_MAPPING);
            MetricsLogger.logJson(REPAY_HB_CODE_METRIC_BIZ_KEY,bizObject);
            return PaymentConstants.USER_PAY_DEF_HB_CODE;
        }
        return hbCode;
    }


    private JSONObject getMappingConfigDefaultIfCacheNull(JSONObject metricJson){
        JSONObject mappingConfigJson;
        try {
            mappingConfigJson = keys.get(HB_MSG_CODE_MAPPING_KEY,this::getMappingConfig);
        } catch (ExecutionException e) {
            mappingConfigJson = getMappingConfig();
            metricJson.put(METRIC_ERROR,StringUtils.defaultIfBlank(e.getMessage(),e.getLocalizedMessage()));
            MetricsLogger.logJson(REPAY_HB_CODE_METRIC_BIZ_KEY,metricJson);
        }
        return mappingConfigJson;
    }



    private JSONObject getMappingConfig(){
        List<String> appListConfigItem = paymentConfigs.getRepayMsgHbCodeMappingConfigList();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(HB_MSG_CONVERT_LIST, Lists.newArrayList());
        for(String configItem : appListConfigItem){
            RespMessageMappingHBCodeConfig mappingConfig = confClient.getValueByKey(configItem, RespMessageMappingHBCodeConfig.class);
            if(mappingConfig != null){
                if(CollectionUtils.isNotEmpty(mappingConfig.getMsgConvertList())){
                    jsonObject.getObject(HB_MSG_CONVERT_LIST, ArrayList.class).addAll(mappingConfig.getMsgConvertList());
                }
                if(CollectionUtils.isNotEmpty(mappingConfig.getRespMessageMappingHBCodes())){
                    mappingConfig.getRespMessageMappingHBCodes().forEach(respMessageMappingHBCode -> jsonObject.put(respMessageMappingHBCode.getRespMessage(),respMessageMappingHBCode.getHbCode()));
                }
            }
        }
        return jsonObject;
    }



    /**
     * 根据渠道方返回的 message 返回对应的 hb code
     *
     * @param thirdPartyMessage
     * @param thirdPartyChannel
     * @return
     */
    public Integer getHBCodeByRespMessage(ValidationResultEnum resultStatus, String thirdPartyMessage, String thirdPartyChannel) {

        if (ValidationResultEnum.SUCCESS.equals(resultStatus)) {
            // 交易成功
            return paymentConfigs.getRespMessageMappingHBCodeConfig().getHbSuccessCode();
        }

        RespMessageMappingHBCodeConfig hBCodeConfig = collectConfplusRespMessageMappingHBCode();
        if (StringUtils.isBlank(thirdPartyMessage)) {
            // 响应描述为空，返回响应描述为空话术

            log.warn("GetHBCodeByRespMessage thirdPartyMessage is null, thirdPartyChannel={} thirdPartyMessage={}", thirdPartyChannel, thirdPartyMessage);
            return hBCodeConfig.getNoRespMsgHBCode();
        }

        // 当前 respCode 对应的 hb code
        List<RespMessageMappingHBCodeConfig.RespMessageMappingHBCode> respMessageMappingHBCodes = hBCodeConfig.getRespMessageMappingHBCodes().stream()
                .filter(respMessageMappingHBCode -> respMessageMappingHBCode.getRespMessage().equals(thirdPartyMessage))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(respMessageMappingHBCodes)) {
            // thirdPartyMessage 对应的 code 未配置

            log.warn("GetHBCodeByRespMessage thirdPartyMessage mapping hbCode not exist in config, thirdPartyChannel={} thirdPartyMessage={}", thirdPartyChannel, thirdPartyMessage);
            return hBCodeConfig.getHbDefCode();
        }

        if (respMessageMappingHBCodes.size() > 1) {
            // 一个 thirdPartyMessage 只能对应一个 code

            log.warn("GetHBCodeByRespMessage one thirdPartyMessage mapping mul hbCode thirdPartyMessage={} hbCode={}", thirdPartyMessage, respMessageMappingHBCodes);
        }
        return respMessageMappingHBCodes.get(0).getHbCode();
    }

    /**
     * 将多个confplus配置中的code聚合成一个
     *
     * @return
     */
    private RespMessageMappingHBCodeConfig collectConfplusRespMessageMappingHBCode() {

        RespMessageMappingHBCodeConfig respMessageMappingHBCodeConfig = paymentConfigs.getRespMessageMappingHBCodeConfig();
        respMessageMappingHBCodeConfig.getRespMessageMappingHBCodes().addAll(paymentConfigs.getRespMessageMappingHBCodeConfig1().getRespMessageMappingHBCodes());
        respMessageMappingHBCodeConfig.getRespMessageMappingHBCodes().addAll(paymentConfigs.getRespMessageMappingHBCodeConfig2().getRespMessageMappingHBCodes());
        respMessageMappingHBCodeConfig.getRespMessageMappingHBCodes().addAll(paymentConfigs.getRespMessageMappingHBCodeConfig3().getRespMessageMappingHBCodes());

        return respMessageMappingHBCodeConfig;
    }
}
