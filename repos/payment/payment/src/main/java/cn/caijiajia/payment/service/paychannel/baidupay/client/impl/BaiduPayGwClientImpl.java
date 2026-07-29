package cn.caijiajia.payment.service.paychannel.baidupay.client.impl;

import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.BaiduDxmPayGwApi;
import cn.caijiajia.payment.service.paychannel.baidupay.client.IBaiduPayClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/26
 */
@Component
public class BaiduPayGwClientImpl implements IBaiduPayClient {

    @Autowired
    private IPayGwClient payGwClient;

    @Override
    public String fullCardPaySubmit(Map<String, String> map) {
        return payGwClient.doPostBaiduDxmPayFormGbk(BaiduDxmPayGwApi.BAIDU_DXM_PAY_FULL_CARD_SUBMIT, map);
    }

    @Override
    public String fullCardPayResult(LinkedHashMap<String, String> map) {
        return payGwClient.doPostBaiduDxmPayFormGbk(BaiduDxmPayGwApi.BAIDU_DXM_PAY_FULL_CARD_RESULT, map);
    }

    @Override
    public String cancelOrder(LinkedHashMap<String, String> map) {
        return payGwClient.doPostBaiduDxmPayFormGbk(BaiduDxmPayGwApi.BAIDU_DXM_PAY_CANCEL_ORDER, map);
    }
}
