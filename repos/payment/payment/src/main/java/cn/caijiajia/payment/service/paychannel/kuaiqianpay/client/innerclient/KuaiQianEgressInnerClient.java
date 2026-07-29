package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.innerclient;

import cn.caijiajia.payment.service.common.egress.IPaymentDynamicAliasClient;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.converter.KqJaxbConverter;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base.MasMessage;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.config.bo.CommonConfig;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.KqBizType;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
@Slf4j
@Service
public class KuaiQianEgressInnerClient {

    @Autowired
    private KqJaxbConverter kqJaxbConverter;

    @Autowired
    private IPaymentDynamicAliasClient paymentDynamicAliasClient;

    public JSONObject sendRequest(KqBizType kqBizType, MasMessage req, CommonConfig commonConfig) {
        String request = kqJaxbConverter.marshal(req);
        String respStr = paymentDynamicAliasClient.doPostKuaiQianXml(kqBizType, request, commonConfig.getMerchantId(), commonConfig.getKeyStorePassWord());
        return kqJaxbConverter.unmarshal(kqBizType, respStr);
    }
}
