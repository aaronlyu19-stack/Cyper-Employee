package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.ConfirmAndCancelPayReq;
import cn.caijiajia.paymentengine.common.request.PayReq;
import cn.caijiajia.paymentengine.common.request.PayResultReq;
import cn.caijiajia.paymentengine.common.request.TryPayReq;
import cn.caijiajia.paymentengine.common.response.PayResp;
import cn.caijiajia.paymentengine.common.response.PayTradeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

@FeignClient(name = "paymentengine", path = "/paymentengine")
public interface PayFeignClient {
    /**
     * 支付接口
     */
    @RequestMapping(value = "/pay/submit", method = RequestMethod.POST)
    PayTradeResp submit(@Valid @RequestBody PayReq payReq);

    /**
     * 支付结果接口
     */
    @RequestMapping(value = "/pay/result", method = RequestMethod.POST)
    PayTradeResp payResult(@RequestBody PayResultReq payResultReq);

    /**
     * 支付之try接口
     */
    @RequestMapping(value = "tryPay", method = RequestMethod.POST)
    PayResp tryPay(@RequestBody TryPayReq tryPayReq);

    /**
     * 支付之confirm接口
     */
    @RequestMapping(value = "confirmPay", method = RequestMethod.POST)
    PayResp confirmPay(@RequestBody ConfirmAndCancelPayReq confirmAndCancelPayReq);

    /**
     * 支付之cancel接口
     */
    @RequestMapping(value = "cancelPay", method = RequestMethod.POST)
    PayResp cancelPay(@RequestBody ConfirmAndCancelPayReq confirmAndCancelPayReq);
}
