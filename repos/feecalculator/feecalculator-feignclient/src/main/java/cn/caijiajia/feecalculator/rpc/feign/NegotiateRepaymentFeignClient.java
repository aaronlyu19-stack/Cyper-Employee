package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.req.negotiate.NegotiateTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.negotiate.NegotiateTrialResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author 1+7
 * @date 2023/11/23 下午3:59
 */
@FeignClient(name = "feecalculator", path = "/feecalculator")
public interface NegotiateRepaymentFeignClient {

    @ApiOperation("协商还款申请试算")
    @PostMapping(value = "/negotiateRepayment/trial")
    NegotiateTrialResp negotiateTrialTrial(@Valid @RequestBody NegotiateTrialReq negotiateTrialReq);
}
