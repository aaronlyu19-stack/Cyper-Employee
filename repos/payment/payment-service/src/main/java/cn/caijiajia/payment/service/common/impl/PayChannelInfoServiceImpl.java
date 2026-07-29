package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.common.PayChannelBankInfo;
import cn.caijiajia.payment.service.common.IPayChannelInfoService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @description
 * @autor GengZhuozhuo
 * @date 2021-11-11
 */
@Slf4j
@Service
public class PayChannelInfoServiceImpl implements IPayChannelInfoService {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private ConfClient confClient;

    @Override
    public PayChannelBankInfo getMappingBankInfo(String bankCode, PayChannelEnum payChannelEnum) {
        Args.notNull(payChannelEnum, "payChannelEnum");

        if (StringUtils.isBlank(bankCode)) {
            return PayChannelBankInfo.builder()
                    .bankCode(null)
                    .build();
        }

        List<String> configList = paymentConfigs.getBankInfoMappingPayChannelConfigList();
        for (String configItem : configList) {
            try {

                // Map<hbBankCode, Map<PayChannelEnum, PayChannelBankInfo>>
                Map<String, JSONObject> bankInfoMappingChannelConfigMap = confClient.getValueByKey(configItem, Map.class);
                if (MapUtils.isEmpty(bankInfoMappingChannelConfigMap)
                        || !bankInfoMappingChannelConfigMap.containsKey(bankCode)) {
                    continue;
                }

                // Map<PayChannelEnum, PayChannelBankInfo>
                JSONObject payChannelBankInfoJson = bankInfoMappingChannelConfigMap.get(bankCode);
                Map<String, JSONObject> payChannelBankInfoMap = payChannelBankInfoJson.toJavaObject(Map.class);
                if (MapUtils.isEmpty(payChannelBankInfoMap)
                        || !payChannelBankInfoMap.containsKey(payChannelEnum.name())) {
                    continue;
                }

                return payChannelBankInfoMap.get(payChannelEnum.name()).toJavaObject(PayChannelBankInfo.class);

            } catch (Exception e) {
                log.error("PayChannelInfoServiceImpl getMappingBankInfo error configItem={}, payChannelEnum={}, bankCode={}", configItem, payChannelEnum, bankCode, e);
            }
        }

        return PayChannelBankInfo.builder()
                .bankCode(null)
                .build();
    }
}
