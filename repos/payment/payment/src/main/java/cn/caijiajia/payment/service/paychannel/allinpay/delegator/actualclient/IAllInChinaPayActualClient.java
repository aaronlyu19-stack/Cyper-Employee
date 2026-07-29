package cn.caijiajia.payment.service.paychannel.allinpay.delegator.actualclient;

import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInChinaPayPayGwApi;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/12/3
 */
@FunctionalInterface
public interface IAllInChinaPayActualClient {

    /**
     * 信用卡还款实际调用接口
     *
     * @param api 请求API
     * @param map 请求参数
     * @return 响应
     */
    String call(AllInChinaPayPayGwApi api, Map<String, String> map);
}
