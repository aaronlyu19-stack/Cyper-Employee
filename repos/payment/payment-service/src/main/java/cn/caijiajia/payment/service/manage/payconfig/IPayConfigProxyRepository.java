package cn.caijiajia.payment.service.manage.payconfig;

import java.util.List;
import java.util.Optional;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
public interface IPayConfigProxyRepository {

    Optional<BizCodeConfig> getBizCodeConfig(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType);

    Optional<BizCodeConfig> getBizCodeConfigBlurPayChannel(String bizCode, BizTypeEnum bizType);

    PayChannelInfo safetyGetPayChannelInfo(PayChannelEnum payChannel);

    MerchantIdInfo safetyGetMerchantIdInfo(PayChannelEnum payChannel, String merchantId);

    List<String> supportChannelList(String bizCode);

    /**
     * 无缓存
     */
    List<MerchantIdInfo> getMerchantIdInfoByPayChannel(PayChannelEnum payChannel);

}
