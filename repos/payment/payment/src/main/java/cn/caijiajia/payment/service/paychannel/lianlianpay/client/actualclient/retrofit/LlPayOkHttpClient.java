package cn.caijiajia.payment.service.paychannel.lianlianpay.client.actualclient.retrofit;

import cn.caijiajia.payment.service.middleware.localhttp.IPaymentLocalHttpClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.LianLianPayGwApi;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.actualclient.ILianLianPayActualClient;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.PostMsg;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayResultInnerReq;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
@Slf4j
public class LlPayOkHttpClient implements ILianLianPayActualClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Resource
    private IPaymentLocalHttpClient paymentHttpClient;

    @Override
    public String instantPay(PostMsg postMsg) {
        return paymentHttpClient.doPostJsonUtf8(LianLianPayGwApi.LIANLIANPAY_INSTANT_PAY, JSON.toJSONString(postMsg), PAY_LOG);
    }

    @Override
    public String instantPayResult(InstantPayResultInnerReq postMsg) {
        return paymentHttpClient.doPostJsonUtf8(LianLianPayGwApi.LIANLIANPAY_INSTANT_PAY_RESULT, JSON.toJSONString(postMsg), PAY_LOG);
    }
}
