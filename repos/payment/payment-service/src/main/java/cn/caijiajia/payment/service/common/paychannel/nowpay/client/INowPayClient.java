package cn.caijiajia.payment.service.common.paychannel.nowpay.client;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/9
 */
public interface INowPayClient {

    /**
     * 支付结果查询
     */
    String doPostPayQuery(Map<String, String> params);

    /**
     * 退款
     */
    String doPostRefund(Map<String, String> params);

    /**
     * 退款结果查询
     */
    String doPostRefundQuery(Map<String, String> params);
}
