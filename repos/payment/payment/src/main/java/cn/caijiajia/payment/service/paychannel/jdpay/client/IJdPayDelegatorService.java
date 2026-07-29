package cn.caijiajia.payment.service.paychannel.jdpay.client;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-07-09
 */
public interface IJdPayDelegatorService {

    Map<String, String> callJDPay(Map<String, String> paramMap, Map<String, String> baseParamMap, Integer timeout);

    Map<String, String> query(Map<String, String> paramMap, Map<String, String> baseParamMap);
}
