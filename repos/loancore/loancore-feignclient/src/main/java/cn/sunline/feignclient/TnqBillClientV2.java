package cn.sunline.feignclient;

import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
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
public interface TnqBillClientV2 {

    /**
     * tnqBill订单查询
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/loancore/tnqBill", method = RequestMethod.POST)
    TnqBillRespFeignV2 tnqBillV2(@RequestBody TNQBillReqFeign req);
}
