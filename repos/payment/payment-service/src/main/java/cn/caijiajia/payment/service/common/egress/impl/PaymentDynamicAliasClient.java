package cn.caijiajia.payment.service.common.egress.impl;

import cn.caijiajia.payment.service.common.egress.IPaymentDynamicAliasClient;
import cn.caijiajia.payment.service.common.egress.egresschannelapi.IEgressChannelApi;
import cn.caijiajia.payment.service.common.egress.service.PaymentDynamicAliasHttpClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019/10/28
 */
@Service
public class PaymentDynamicAliasClient implements IPaymentDynamicAliasClient {

    @Autowired
    private PaymentDynamicAliasHttpClientService paymentDynamicAliasService;

    @Override
    public String doPostKuaiQianXml(IEgressChannelApi api, String content, String merchantId, String passWord) {
        return paymentDynamicAliasService.postXmlUtf8(api.egressPath(merchantId), content, merchantId, passWord);
    }

    @Override
    public String doPostWeChatXml(IEgressChannelApi api, String content, String merchantId) {
        return paymentDynamicAliasService.postXmlUtf8(api.egressPath(merchantId), content);
    }
}
