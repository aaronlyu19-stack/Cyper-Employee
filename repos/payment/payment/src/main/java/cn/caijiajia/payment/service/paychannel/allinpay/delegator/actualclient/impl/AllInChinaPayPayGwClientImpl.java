package cn.caijiajia.payment.service.paychannel.allinpay.delegator.actualclient.impl;

import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInChinaPayPayGwApi;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.actualclient.IAllInChinaPayActualClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/12/5
 */
@Component
public class AllInChinaPayPayGwClientImpl implements IAllInChinaPayActualClient {

    @Autowired
    private IPayGwClient payGwClient;

    @Override
    public String call(AllInChinaPayPayGwApi api, Map<String, String> map) {
        return payGwClient.doPostAllInChinaPayForm(api, map);
    }
}
