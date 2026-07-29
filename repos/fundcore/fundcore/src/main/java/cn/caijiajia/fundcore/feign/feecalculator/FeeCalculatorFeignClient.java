package cn.caijiajia.fundcore.feign.feecalculator;

import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendingTrialResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

/**
 * FeeCalculatorFeignClient
 *
 * @Author huxueqiang
 * @Date 2019-08-12
 * @Version 1.0
 **/
@FeignClient(name = "feecalculator", path = FeeCalculatorFeignClient.CONTRACT_SERVICE_ROOT_PATH)
public interface FeeCalculatorFeignClient {

    String CONTRACT_SERVICE_ROOT_PATH = "/feecalculator";

    /**
     * 放款试算接口
     *
     * @param lendingTrialReq
     */
    @RequestMapping(value = "/lendTrial", method = RequestMethod.POST)
    LendingTrialResp getLendTrial(@Valid @RequestBody LendingTrialReq lendingTrialReq);

}
