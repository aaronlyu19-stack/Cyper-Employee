package cn.caijiajia.payment.service.paychannel.lianlianpay.client.actualclient.paygw;

import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.LianLianPayGwApi;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.actualclient.ILianLianPayActualClient;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.PostMsg;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayResultInnerReq;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
@Component
public class LlPayPayGwClient implements ILianLianPayActualClient {

    @Autowired
    private IPayGwClient payGwClient;

    @Override
    public String instantPay(PostMsg postMsg) {
        return payGwClient.doPostLianLianPayJson(LianLianPayGwApi.LIANLIANPAY_INSTANT_PAY, JSON.toJSONString(postMsg));
    }

    @Override
    public String instantPayResult(InstantPayResultInnerReq postMsg) {
        return payGwClient.doPostLianLianPayJson(LianLianPayGwApi.LIANLIANPAY_INSTANT_PAY_RESULT, JSON.toJSONString(postMsg));
    }
}
