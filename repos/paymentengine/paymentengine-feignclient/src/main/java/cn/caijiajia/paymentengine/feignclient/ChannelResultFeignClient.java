package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.response.ChannelResultResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

/**
 * @description: 查询渠道结果-支付宝需要新增
 * @author: wuqingwu
 * @create: 2021/12/09 15:26
 */
@FeignClient(name = "paymentengine", path = "/paymentengine")
@Deprecated
public interface ChannelResultFeignClient {

    @Deprecated
    @RequestMapping(value = "/channel/getChannelResult", method = RequestMethod.GET)
    ChannelResultResp getChannelResult(@Valid @RequestParam(value = "bizSerial",required = true) String bizSerial);
}
