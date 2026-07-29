package cn.caijiajia.payment.service.creditcardrepay.service;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.CreditCardRepayBaseConfig;
import cn.caijiajia.payment.service.creditcardrepay.channel.ICreditCardRepay;
import cn.caijiajia.payment.service.creditcardrepay.channel.impl.allchinapay.AllInChinaPayCreditCardRepayChannelImpl;
import cn.caijiajia.payment.service.creditcardrepay.channel.impl.allincontractpay.AllinContractPayCreditCardRepayChannelImpl;
import cn.caijiajia.payment.service.creditcardrepay.channel.impl.allinpay.AllinPayCreditCardRepayChannelImpl;
import cn.caijiajia.payment.service.creditcardrepay.channel.impl.paf.PafCreditCardRepayChannelImpl;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.bo.AllInChinaPayBaseConfig;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
@Component
public class CreditRepaySelector {

    @Resource(type = PafCreditCardRepayChannelImpl.class)
    private ICreditCardRepay pafCreditCardRepay;

    @Resource(type = AllinContractPayCreditCardRepayChannelImpl.class)
    private ICreditCardRepay allinContractPayCreditCardRepay;

    @Resource(type = AllinPayCreditCardRepayChannelImpl.class)
    private ICreditCardRepay allinPayCreditCardRepay;

    @Resource(type = AllInChinaPayCreditCardRepayChannelImpl.class)
    private ICreditCardRepay allinChinaPayCreditCardRepay;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PayPropertyValidator validator;

    public ICreditCardRepay selectChannel(CreditCardPayChannel realChannel) {
        switch (realChannel) {
            case PAF_PAY:
                return pafCreditCardRepay;
            case ALLINPAY:
                return allinPayCreditCardRepay;
            case ALLINCONTRACTPAY:
                return allinContractPayCreditCardRepay;
            case ALLIN_CHINAPAY:
                return allinChinaPayCreditCardRepay;
            default:
                throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.CREDIT_CARD_REPAY_CHANNEL_NOT_FOUND, realChannel.name());
        }
    }

    public String safetyMerchantId(CreditCardPayChannel channel) {
        Object configObj = configFunctions.safetyGetCreditCardRepayConfigByChannel(channel);
        CreditCardRepayBaseConfig config = modelMapper.map(configObj, CreditCardRepayBaseConfig.class);
        if (config == null || StringUtils.isBlank(config.getMerchantId())) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.CREDIT_CARD_REPAY_CHANNEL_CONFIG_NOT_FOUND, channel.name());
        }
        return config.getMerchantId();
    }

    public AllInChinaPayBaseConfig safetyAllInChinaPayBaseConfig() {
        Object item = configFunctions.safetyGetCreditCardRepayConfigByChannel(CreditCardPayChannel.ALLIN_CHINAPAY);
        return validator.requireVerified(modelMapper.map(item, AllInChinaPayBaseConfig.class));
    }
}
