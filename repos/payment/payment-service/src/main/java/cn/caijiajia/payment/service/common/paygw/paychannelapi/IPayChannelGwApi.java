package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
public interface IPayChannelGwApi {

    PayGwAppId getPayGwAppId();

    String getPayGwApi();

    String getApiDesc();

    String name();
}
