package cn.caijiajia.payment.service.paychannel.baidupay.client;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/26
 */
public interface IBaiduPayClient {

    String fullCardPaySubmit(Map<String, String> map);

    String fullCardPayResult(LinkedHashMap<String, String> map);

    String cancelOrder(LinkedHashMap<String, String> map);
}
