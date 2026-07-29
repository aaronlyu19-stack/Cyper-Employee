package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.CreditBindCardReq;
import cn.caijiajia.paymentengine.common.response.CreditBindCardResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * @description: 信用卡无码绑卡
 * @author: wuqingwu
 * @create: 2022/08/25 15:55
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/credit")
public interface BindCreditCardFeignClient {

    @ApiOperation("信用卡无码绑卡")
    @RequestMapping(value = "/bindCard", method = RequestMethod.POST)
    CreditBindCardResp bindCard(CreditBindCardReq req);
}
