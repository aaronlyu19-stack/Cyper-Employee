package cn.caijiajia.repayengine.client.feign;


import cn.caijiajia.paymentcore.common.req.PayReq;
import cn.caijiajia.paymentcore.common.req.PayResultReq;
import cn.caijiajia.paymentcore.common.resp.PayTradeResp;
import cn.caijiajia.paymentcore.feignclient.PayFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author lizhenjie
 * @desc paymentcore feign 调用
 * @date 2019-07-19 16:17
 */
@Service
public class PaymentCoreClient {

    @Autowired
    private PayFeignClient payFeignClient;

    public PayTradeResp userPay(PayReq payReq) {
        return payFeignClient.submit(payReq);
    }

    public PayTradeResp queryPayResult(PayResultReq payResultReq) {
        return payFeignClient.payResult(payResultReq);
    }

}
