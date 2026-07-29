package cn.caijiajia.payment.service.manage.payconfig.impl;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PayChannelBaseConfig;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * @author liMingLiang
 * @date 2019/9/6
 */
@Component
public class PayChannelConfigFunctions {

    @Autowired
    private PaymentConfigs paymentConfigs;

    public PayChannelBaseConfig.NowPayBaseConfig safetyNowPayChannelBaseConfig() {
        return safetyPayChannelConfig(PayChannelBaseConfig::getNowPay);
    }

    public PayChannelBaseConfig.LianLianPayBaseConfig safetyLianLianPayChannelBaseConfig() {
        return safetyPayChannelConfig(PayChannelBaseConfig::getLianLianPay);
    }

    private <T> T safetyPayChannelConfig(Function<PayChannelBaseConfig, T> function) {
        PayChannelBaseConfig config = paymentConfigs.getPayChannelBaseConfig();
        if (config == null || function.apply(config) == null) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.LIANLIAN_CONFIG_NOT_FOUND, JSON.toJSONString(config));
        }
        return function.apply(config);
    }
}
