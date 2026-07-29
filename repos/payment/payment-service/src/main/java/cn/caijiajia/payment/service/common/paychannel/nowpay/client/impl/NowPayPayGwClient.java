package cn.caijiajia.payment.service.common.paychannel.nowpay.client.impl;

import cn.caijiajia.payment.service.common.paychannel.nowpay.client.INowPayClient;
import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.NowPayGwApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/9
 */
@Component
public class NowPayPayGwClient implements INowPayClient {

    @Autowired
    private IPayGwClient payGwClient;

    @Override
    public String doPostPayQuery(Map<String, String> params) {
        return payGwClient.doPostNowPayForm(NowPayGwApi.NOWPAY_PAY_RESULT, params);
    }

    @Override
    public String doPostRefund(Map<String, String> params) {
        return payGwClient.doPostNowPayForm(NowPayGwApi.NOWPAY_REFUND_SUBMIT, params);
    }

    @Override
    public String doPostRefundQuery(Map<String, String> params) {
        return payGwClient.doPostNowPayForm(NowPayGwApi.NOWPAY_REFUND_RESULT, params);
    }

}
