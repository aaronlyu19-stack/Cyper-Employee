package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.SdRefundChargeUpSubmitReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface RefundFeignClient {

    @RequestMapping(value = "/refund/single/submit", method = RequestMethod.POST)
    void submitRefundSingle(@RequestBody List<SdRefundChargeUpSubmitReq> sdSubmitReqs);

}
