package cn.sunline.feignclient;

import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @Author: Qin Ling
 * @Description:
 * @Date:Create：in 2020/9/19 16:05
 */
@FeignClient(name = "loancore")
public interface TnqBillClient {
    @Deprecated
    @ResponseBody
    @RequestMapping(value = "/loancore/tnqBill", method = RequestMethod.POST)
    TNQBillRespFeign tnqBill(@RequestBody TNQBillReqFeign req);
}
