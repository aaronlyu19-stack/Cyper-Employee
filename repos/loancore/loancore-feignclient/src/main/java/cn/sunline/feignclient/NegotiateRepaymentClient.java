package cn.sunline.feignclient;

import cn.sunline.cls.own.service.api.tfm.proto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 10:36
 */
@ResponseBody
@FeignClient(name = "loancore", path = "/loancore/negotiateRepayment")
public interface NegotiateRepaymentClient {

    @RequestMapping(value = "/apply", method = RequestMethod.POST)
    NegotiateRepaymentResp apply(@RequestBody NegotiateRepaymentApplyReq req);

    @RequestMapping(value = "/confirm", method = RequestMethod.POST)
    NegotiateRepaymentResp confirm(@RequestBody NegotiateRepaymentConfirmReq req);

    @RequestMapping(value = "/cancel", method = RequestMethod.POST)
    NegotiateRepaymentResp cancel(@RequestBody NegotiateRepaymentCancelReq req);

    @RequestMapping(value = "/query/record", method = RequestMethod.POST)
    NegotiateRepaymentQueryResp queryRecord(@RequestBody NegotiateRepaymentQueryReq req);

}