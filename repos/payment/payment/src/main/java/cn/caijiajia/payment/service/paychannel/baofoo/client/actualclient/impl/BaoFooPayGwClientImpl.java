package cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.impl;

import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.BaoFooPayGwApi;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.IBaoFooPayHttpClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/29
 */
@Component
public class BaoFooPayGwClientImpl implements IBaoFooPayHttpClient {

    @Autowired
    private IPayGwClient iPayGwClient;

    @Override
    public String doPostFormContractPay(Map<String, String> params) {
        return iPayGwClient.doPostBaoFooPayForm(BaoFooPayGwApi.BAOFOOPAY_CONTRACT_PAY, params);
    }

    @Override
    public String doPostFormValidationCard(Map<String, String> params) {
        return iPayGwClient.doPostBaoFooPayForm(BaoFooPayGwApi.BAOFOOPAY_CARD_CERTIFICATION, params);
    }

    @Override
    public String doPostFormUserPay(Map<String, String> params) {
        return iPayGwClient.doPostBaoFooPayForm(BaoFooPayGwApi.BAOFOOPAY_USER_PAY, params);
    }

    @Override
    public String doPostFormMerchPaySubmit(Map<String, String> params) {
        return iPayGwClient.doPostBaoFooPayForm(BaoFooPayGwApi.BAOFOOPAY_MERCH_PAY_SUBMIT, params);
    }

    @Override
    public String doPostFormMerchPayResult(Map<String, String> params) {
        return iPayGwClient.doPostBaoFooPayForm(BaoFooPayGwApi.BAOFOOPAY_MERCH_PAY_RESULT, params);
    }
}
