package cn.caijiajia.payment.service.common.egress;

import cn.caijiajia.payment.service.common.egress.egresschannelapi.IEgressChannelApi;

/**
 * @author liMingLiang
 * @date 2019/10/28
 */
public interface IPaymentDynamicAliasClient {

    String doPostKuaiQianXml(IEgressChannelApi api, String content, String merchantId, String passWord);

    String doPostWeChatXml(IEgressChannelApi api, String content, String merchantId);
}
