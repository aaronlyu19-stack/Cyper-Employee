package cn.caijiajia.payment.service.paychannel.baidupay.client.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.BaiduPayProperty;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * @author huangchengkang
 * @date 2020/12/03
 */
@Component
public class BaiduPayConfigProvider {

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private PayPropertyValidator validator;

    public BaiduPayProperty safetyObtain(String merchantId) {
        return payChannelConfigGather.safetyBaiduPayPropertyByMerchantId(merchantId);
    }

    /**
     * 获取商户信息
     *  体系化取数会使用
     *
     * @param bizCode
     * @param bizType
     * @param merchantId
     * @return
     */
    public BaiduPayProperty safetyObtain(String bizCode, BizTypeEnum bizType, String merchantId) {
        BaiduPayProperty channelConfig = getChannelConfig(bizCode, bizType, merchantId).orElseThrow(createConfigNotFoundException(bizCode, bizType));

        validator.validate(channelConfig);
        return channelConfig;
    }

    private Optional<BaiduPayProperty> getChannelConfig(String bizCode, BizTypeEnum bizType, String merchantId) {
        if (StringUtils.isBlank(merchantId)) {
            merchantId = payConfigCommonGather.merchantIdInitialize(bizCode, PayChannelEnum.BAIDUFULLCARDPAY, bizType).orElseThrow(createConfigNotFoundException(bizCode, bizType));
        }
        return Optional.of(payChannelConfigGather.safetyBaiduPayPropertyByMerchantId(merchantId));

    }

    private Supplier<CjjServerException> createConfigNotFoundException(String bizCode, BizTypeEnum bizType) {
        return () -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAY_CHANNEL_BASE_CONFIG_NOT_FOUND, "bizCode:" + bizCode + ", bizType:" + bizType);
    }
}
