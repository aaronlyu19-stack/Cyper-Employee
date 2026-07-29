package cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/29
 */
public interface IBaoFooPayHttpClient {

    String doPostFormContractPay(Map<String, String> params);

    String doPostFormValidationCard(Map<String, String> params);

    String doPostFormUserPay(Map<String, String> params);

    String doPostFormMerchPaySubmit(Map<String, String> params);

    String doPostFormMerchPayResult(Map<String, String> params);
}
