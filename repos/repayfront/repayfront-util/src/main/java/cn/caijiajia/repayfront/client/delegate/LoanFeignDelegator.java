package cn.caijiajia.repayfront.client.delegate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * Created by zengxiaojie on 2019/07/07.
 */
@FeignClient(value = "loan",path = "/loan")
public interface LoanFeignDelegator {

    @GetMapping("/stagePlans/count")
    Integer getAheadNotRepayPlanCount(@RequestParam("orderNo") String orderNo, @RequestParam("stageNo") Integer stageNo);

}
