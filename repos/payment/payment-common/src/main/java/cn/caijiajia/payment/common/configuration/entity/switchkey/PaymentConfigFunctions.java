package cn.caijiajia.payment.common.configuration.entity.switchkey;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PayMgrCorporateMerchPayConfig;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.CreditCardRepayChannelConfig;
import cn.caijiajia.payment.common.configuration.entity.CreditCardRepayMarketingBalanceAlertConfig;
import cn.caijiajia.payment.common.configuration.entity.InnerCorporateMerchPayConfig;
import cn.caijiajia.payment.common.configuration.entity.PayGwBaseConfig;
import cn.caijiajia.payment.common.configuration.entity.merchpay.CommonConfig;
import cn.caijiajia.payment.common.configuration.entity.merchpay.InnerConfigComponent;
import cn.caijiajia.payment.common.configuration.entity.merchpay.PayMgrConfigComponent;
import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchWithUidGrayConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * @author liMingLiang
 * @date 2019-02-20
 */
@Component
public class PaymentConfigFunctions {

    @Autowired
    private PaymentConfigs paymentConfigs;

    /**
     * 是否打开指定开关，包含uid灰度
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch, String uid) {
        return FunSwitchWithUidGrayConfig.isSwitchOn(funSwitch.getSwitch(), paymentConfigs.getFunGraySwitch(), uid);
    }

    /**
     * 是否打开指定开关
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch) {
        return isSwitchOn(funSwitch, null);
    }

    public Stream<String> payGwSuppressErrorMsgStream() {
        return PayGwBaseConfig.suppressErrorMsgStream(paymentConfigs);
    }

    /**
     * 获取信用卡还款相关配置
     */
    public Object safetyGetCreditCardRepayConfigByChannel(CreditCardPayChannel channel) {
        CreditCardRepayChannelConfig creditCardRepayChannelConfig = paymentConfigs.getCreditCardRepayChannelConfig();
        if (creditCardRepayChannelConfig != null) {
            Object channelConfigItem = creditCardRepayChannelConfig.getByChannel(channel);
            if (channelConfigItem != null) {
                return channelConfigItem;
            }
        }
        throw new CjjServerException(ErrorRspCodeEnum.CREDIT_CARD_REPAY_CHANNEL_CONFIG_NOT_FOUND.getCode(), ErrorRspCodeEnum.CREDIT_CARD_REPAY_CHANNEL_CONFIG_NOT_FOUND.getMsg(), "CreditCardPayChannel:" + channel.name());
    }

    /**
     * 分渠道营销池预警配置
     */
    public CreditCardRepayMarketingBalanceAlertConfig.ChannelConfigItem safetyGetMarketingBalanceAlertByChannel(CreditCardPayChannel channel) {
        CreditCardRepayMarketingBalanceAlertConfig config = paymentConfigs.getCreditCardRepayMarketingBalanceAlertConfig();
        if (config != null) {
            CreditCardRepayMarketingBalanceAlertConfig.ChannelConfigItem channelConfigItem = config.getByChannel(channel);
            if (channelConfigItem != null) {
                return channelConfigItem;
            }
        }
        throw new CjjServerException(ErrorRspCodeEnum.CREDIT_CARD_REPAY_MARKETING_BALANCE_CONFIG_NOT_FOUND.getCode(), ErrorRspCodeEnum.CREDIT_CARD_REPAY_MARKETING_BALANCE_CONFIG_NOT_FOUND.getMsg(), "CreditCardPayChannel:" + channel.name());
    }

    /**
     * 获取公对公打款基础配置
     */
    public CommonConfig safetyGetCorporateMerchPayByBizCode(String bizCode) {
        CommonConfig commonConfig = getCorporateMerchPayNoException(bizCode);
        if (commonConfig == null) {
            throw new CjjServerException(ErrorRspCodeEnum.CORPORATE_MERCH_PAY_CONFIG_NOT_FOUND.getCode(), ErrorRspCodeEnum.CORPORATE_MERCH_PAY_CONFIG_NOT_FOUND.getMsg(), "bizCode:" + bizCode);
        }
        return commonConfig;
    }

    /**
     * 获取公对公打款基础配置
     */
    private CommonConfig getCorporateMerchPayNoException(String bizCode) {
        InnerCorporateMerchPayConfig innerConfig = paymentConfigs.getInnerCorporateMerchPayConfig();
        PayMgrCorporateMerchPayConfig payMgrConfig = paymentConfigs.getPayMgrCorporateMerchPayConfig();
        if (payMgrConfig == null || innerConfig == null) {
            return null;
        }
        PayMgrConfigComponent payMgrItem = payMgrConfig.getByBizCode(bizCode);
        InnerConfigComponent innerItem = innerConfig.getByBizCode(bizCode);
        if (payMgrItem == null || innerItem == null) {
            return null;
        }
        return CommonConfig.builder()
                .merchPayTargetAccountNo(payMgrItem.getMerchPayTargetAccountNo())
                .merchPayTargetAccountName(payMgrItem.getMerchPayTargetAccountName())
                .merchPayTargetAccountBankCode(payMgrItem.getMerchPayTargetAccountBankCode())
                .merchPayTargetAccountUnionBank(payMgrItem.getMerchPayTargetAccountUnionBank())
                .purpose(payMgrItem.getPurpose())
                .withdrawSourceAccountNo(innerItem.getWithdrawSourceAccountNo())
                .withdrawTargetAccountNo(innerItem.getWithdrawTargetAccountNo())
                .build();
    }

    public String replaceSerialToken(String serial, int index) {
        Optional<String> prefix = fetchCommonSerialPrefix();
        return prefix.map(s -> new StringBuilder(serial).replace(index, index + 1, s).toString()).orElse(serial);
    }

    private Optional<String> fetchCommonSerialPrefix() {
        String serialPrefix = StringUtils.trimToNull(paymentConfigs.getCommonSerialPrefix());
        return Optional.ofNullable(serialPrefix);
    }
}
