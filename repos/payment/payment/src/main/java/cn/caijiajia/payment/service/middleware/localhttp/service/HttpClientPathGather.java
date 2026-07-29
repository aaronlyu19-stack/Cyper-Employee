package cn.caijiajia.payment.service.middleware.localhttp.service;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.common.configuration.entity.PayChannelBaseUrlConfig;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Component
public class HttpClientPathGather {

    @Autowired
    private Configs configs;

    public String calcSpecifiedPath(IPayChannelGwApi gwApi) {
        if (BooleanUtils.isTrue(safetyPayChannelBaseUrlConfig(gwApi).getEgressEnabled())) {
            return calcEgressAbsolutePath(gwApi);
        }
        return calcRealAbsolutePath(gwApi);
    }

    public String calcEgressRelativePath(IPayChannelGwApi gwApi) {
        return safetyPayChannelBaseUrlConfig(gwApi).calcEgressRelativePath(gwApi.name());
    }

    private String calcEgressAbsolutePath(IPayChannelGwApi gwApi) {
        return safetyPayChannelBaseUrlConfig(gwApi).calcEgressAbsolutePath(gwApi.name());
    }

    private String calcRealAbsolutePath(IPayChannelGwApi gwApi) {
        return safetyPayChannelBaseUrlConfig(gwApi).calcRealAbsolutePath(gwApi.name());
    }

    private PayChannelBaseUrlConfig safetyPayChannelBaseUrlConfig(IPayChannelGwApi gwApi) {
        PayChannelBaseUrlConfig baseUrlConfig = configs.getPayChannelBaseUrlConfig();
        if (baseUrlConfig == null) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND, gwApi.name());
        }
        return baseUrlConfig;
    }
}
