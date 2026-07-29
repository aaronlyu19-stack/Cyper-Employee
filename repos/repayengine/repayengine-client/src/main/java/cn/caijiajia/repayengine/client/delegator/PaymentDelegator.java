package cn.caijiajia.repayengine.client.delegator;

import cn.caijiajia.repayengine.client.wrapper.PaymenTransResultWrapper;
import cn.caijiajia.repayengine.client.wrapper.WechatRefundWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "payment", path = "/payment")
public interface PaymentDelegator {

    @PutMapping(value = "/wechat/refund")
    PaymenTransResultWrapper weChatRefund(@RequestBody WechatRefundWrapper wechatRefundWrapper);
}
