package cn.caijiajia.payment.service.paychannel.allinpay.service;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfig;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.manage.AllInPayProperty;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @author liMingLiang
 * @date 2019-06-19
 */
@Service
public class AllInPayConfigGather {

    private static final String COMMON_MERCH_PAY_BUSINESS_CODE = "09900";

    /**
     * 代付还款
     */
    private static final String MERCH_PAY_COMMON_MERCH_PAY_BUSINESS_CODE = "09100";
    /**
     * 信用卡还款
     */
    private static final String CREDIT_CARD_MERCH_PAY_BUSINESS_CODE = "09300";
    private static final String COMMON_USER_PAY_BUSINESS_CODE = "19900";

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Autowired
    private Configs configs;

    @Autowired
    private PaymentConfigs paymentConfigs;

    public AllinpayRequestBo allInPayConfigDefault(String bizCode, BizTypeEnum bizType) {
        Args.notNull(bizType, "bizType 不能为空");
        Args.notBlank(bizCode, "bizCode 不能为空");

        String merchantId = payConfigCommonGather.merchantIdInitialize(bizCode, PayChannelEnum.ALLINPAY, bizType)
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_MERCHANT_ID_NOT_FOUND, "bizCode:" + bizCode + ", bizType:" + bizType));
        AllInPayProperty allInPayProperty = payChannelConfigGather.safetyAllInPayPropertyByMerchantId(merchantId);
        return buildAllInPayRequestBo(allInPayProperty, bizType);
    }

    public AllinpayRequestBo allInPayConfigOfMerchantId(String merchantId, BizTypeEnum bizType) {
        Args.notBlank(merchantId, "merchantId 不能为空");
        Args.notNull(bizType, "bizType 不能为空");

        AllInPayProperty allInPayProperty = payChannelConfigGather.safetyAllInPayPropertyByMerchantId(merchantId);
        return buildAllInPayRequestBo(allInPayProperty, bizType);
    }

    private AllinpayRequestBo buildAllInPayRequestBo(AllInPayProperty allInPayProperty, BizTypeEnum bizType) {
        AllinpayInfo allinpayInfo = new AllinpayInfo();
        allinpayInfo.setUserName(allInPayProperty.getUserName());
        allinpayInfo.setUserPass(allInPayProperty.getUserPass());
        return AllinpayRequestBo.builder()
                .pubKeyPath(allInPayProperty.getPubKeyStorePath().toString())
                .password(allInPayProperty.getKeyStorePassWord())
                .priKeyPath(allInPayProperty.getPriKeyStorePath().toString())
                .allinpayInfo(allinpayInfo)
                .timeout(getTimeOut())
                .merchantId(allInPayProperty.getMerchantId())
                .businessCode(calcBusinessCode(bizType))
                .build();
    }

    private String calcBusinessCode(BizTypeEnum bizType) {
        switch (bizType) {
            case CORPORATE_MERCH_PAY:
                return CREDIT_CARD_MERCH_PAY_BUSINESS_CODE;
            case MERCH_PAY:
                return MERCH_PAY_COMMON_MERCH_PAY_BUSINESS_CODE;
            case CERTIFICATION:
            case CONTRACT_CERTIFICATION:
            case WITHHOLD:
            case CONTRACT_WITHHOLD:
                String businessCode = getBusinessCodeFromConfig(bizType);
                if (!StringUtils.isBlank(businessCode)) {
                    return businessCode;
                }
                // todo 后续线上稳定了，兜底值修改为线上全量的 code
                return COMMON_USER_PAY_BUSINESS_CODE;
            default:
                throw new UnsupportedOperationException("通联支付不支持该业务类型：" + bizType.name() + "#" + bizType.getMessage());
        }
    }

    private Integer getTimeOut() {
        Integer timeout = null;
        if (configs.getChannelsTimeOutTime() != null) {
            Map<String, Integer> timeMap = configs.getChannelsTimeOutTime();
            timeout = timeMap.get(PayChannelEnum.ALLINPAY.name());
        }
        return timeout;
    }

    /**
     * 从配置中获取 businessCode
     *
     * @param bizType
     * @return
     */
    private String getBusinessCodeFromConfig(BizTypeEnum bizType) {
        UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.ALLINPAY);
        if (Objects.isNull(thirdPartyChannelConfig)) {
            return null;
        }

        return thirdPartyChannelConfig.getIndividualizationParamMap().get(UserPayConfig.INDIVIDUALIZATION_PARAM_MAP_KEY_ALLINPAY_BUSINESSCODE);
    }
}
