package cn.caijiajia.payment.service.paychannel.yqb.impl;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.configuration.entity.CreditCardRepayMarketingBalanceAlertConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-02-20
 */
@Service
public class YqbFunctions {

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Autowired
    private ModelMapper modelMapper;

    public YqbBaseConfig getYqbConfig() {
        Object item = configFunctions.safetyGetCreditCardRepayConfigByChannel(CreditCardPayChannel.PAF_PAY);
        return modelMapper.map(item, YqbBaseConfig.class);
    }

    public CreditCardRepayMarketingBalanceAlertConfig.ChannelConfigItem getMarketingBalanceAlertConfig() {
        return configFunctions.safetyGetMarketingBalanceAlertByChannel(CreditCardPayChannel.PAF_PAY);
    }
}
