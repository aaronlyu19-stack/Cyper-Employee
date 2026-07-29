package cn.caijiajia.payment.service.common.card;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.payment.client.wrapper.paygw.CardBinGateWayResp;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.CardBinBankNameMappedConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 卡bin的AOP
 *
 * @version 1.0.0
 * @date 2021/10/22
 */
@Slf4j
@Aspect
@Component
public class CardBinAspect {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private ConfClient confClient;


    @Pointcut("execution(* cn.caijiajia.payment.client.feign.paygw.ICardBinGateWayClient.queryCardBin(..))")
    public void getCardBinPointcut() {
    }


    @AfterReturning(value = "getCardBinPointcut()", returning = "respObject")
    public void afterQueryCardBin(JoinPoint joinPoint, Object respObject) {
        if (respObject == null) {
            return;
        }
        if (respObject instanceof CardBinGateWayResp) {
            CardBinGateWayResp cardBinGateWayResp = (CardBinGateWayResp) respObject;
            Map<String, CardBinBankNameMappedConfig> bankNameMappingConfig = getMappingConfig();
            String bankNameFromPayChannel = cardBinGateWayResp.getBankName();
            if (StringUtils.isNotBlank(bankNameFromPayChannel) && MapUtils.isNotEmpty(bankNameMappingConfig) && bankNameMappingConfig.get(bankNameFromPayChannel) != null) {
                cardBinGateWayResp.setBankName(bankNameMappingConfig.get(bankNameFromPayChannel).getBankName());
                cardBinGateWayResp.setBankShortName(bankNameMappingConfig.get(bankNameFromPayChannel).getBankShortName());
                cardBinGateWayResp.setBankAbbr(bankNameMappingConfig.get(bankNameFromPayChannel).getBankAbbr());
            } else {
                cardBinGateWayResp.setBankShortName(bankNameFromPayChannel);
            }
        }

    }

    private Map<String, CardBinBankNameMappedConfig> getMappingConfig() {
        List<String> configList = paymentConfigs.getCardBinBankNameMappingConfigList();
        Map<String, CardBinBankNameMappedConfig> resultMap = Maps.newHashMap();
        for (String configItem : configList) {
            Map<String, JSONObject> mappingConfig = confClient.getValueByKey(configItem, Map.class);
            if (mappingConfig == null) {
                continue;
            }
            mappingConfig.forEach((k, v) -> {
                if (v != null) {
                    resultMap.put(k, JSON.parseObject(v.toJSONString(), CardBinBankNameMappedConfig.class));
                } else {
                    resultMap.put(k, null);
                }
            });
        }
        return resultMap;
    }


}
