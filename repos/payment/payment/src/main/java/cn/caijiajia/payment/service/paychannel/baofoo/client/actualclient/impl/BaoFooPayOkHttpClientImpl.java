package cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.impl;

import cn.caijiajia.payment.service.middleware.localhttp.IPaymentLocalHttpClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.BaoFooPayGwApi;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.IBaoFooPayHttpClient;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/29
 */
@Slf4j
public class BaoFooPayOkHttpClientImpl implements IBaoFooPayHttpClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPaymentLocalHttpClient paymentHttpClient;

    @Override
    public String doPostFormContractPay(Map<String, String> params) {
        return paymentHttpClient.doPostFormUtf8(BaoFooPayGwApi.BAOFOOPAY_CONTRACT_PAY, params, PAY_LOG);
    }

    @Override
    public String doPostFormValidationCard(Map<String, String> params) {
        return paymentHttpClient.doPostFormUtf8(BaoFooPayGwApi.BAOFOOPAY_CARD_CERTIFICATION, params, PAY_LOG);
    }

    @Override
    public String doPostFormUserPay(Map<String, String> params) {
        return paymentHttpClient.doPostFormUtf8(BaoFooPayGwApi.BAOFOOPAY_USER_PAY, params, PAY_LOG);
    }

    @Override
    public String doPostFormMerchPaySubmit(Map<String, String> params) {
        return paymentHttpClient.doPostFormUtf8(BaoFooPayGwApi.BAOFOOPAY_MERCH_PAY_SUBMIT, params, PAY_LOG);
    }

    @Override
    public String doPostFormMerchPayResult(Map<String, String> params) {
        return paymentHttpClient.doPostFormUtf8(BaoFooPayGwApi.BAOFOOPAY_MERCH_PAY_RESULT, params, PAY_LOG);
    }
}
