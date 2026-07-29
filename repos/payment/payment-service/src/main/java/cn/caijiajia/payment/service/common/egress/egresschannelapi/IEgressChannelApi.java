package cn.caijiajia.payment.service.common.egress.egresschannelapi;


import cn.caijiajia.payment.common.constant.PayGwAppId;

/**
 * @author liMingLiang
 * @date 2019/10/28
 */
public interface IEgressChannelApi {

    PayGwAppId getPayGwAppId();

    String getApiDesc();

    String egressPath(String merchantId);
}
