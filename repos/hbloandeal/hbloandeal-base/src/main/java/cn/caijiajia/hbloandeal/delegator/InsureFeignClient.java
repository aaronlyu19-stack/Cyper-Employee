package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.insure.common.Req.InsureCheckReq;
import cn.caijiajia.insure.common.Resp.InsureCheckResp;
import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import cn.caijiajia.insure.common.Resp.InsuredInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * LoanStageOrderFeignClient - InsureDelegator
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "insure", path = "/insure")
public interface InsureFeignClient {

    @GetMapping("/insureChannels")
    InsureQueryResp queryInsureChannels(@RequestParam("uid") String uid,
                                        @RequestParam("loanAmount") String loanAmount,
                                        @RequestParam("loanStage") String loanStage,
                                        @RequestParam("loanChannel") String loanChannel,
                                        @RequestParam("fromChannel") String fromChannel);

    @GetMapping("/insuredInfo")
    InsuredInfoResp insuredInfoQuery(@RequestParam("orderNo") String orderNo);

    @PostMapping("/checkInsure")
    InsureCheckResp checkInsure(@RequestBody InsureCheckReq insureCheckReq);

}
