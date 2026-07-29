package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.v2.req.loan.LoanExtraFeeTrialReq;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialLightReq;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanExtraFeeTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author yinjiaqi
 * @Date 2020/5/11 10:04
 */
@FeignClient(name = "feecalculator", path = "/feecalculator")
public interface LoanTrialFeignClient {

    @ApiOperation("重资产借款试算")
    @PostMapping(value = "/loanTrial")
    LoanTrialResp getLoanTrial(@Valid @RequestBody LoanTrialReq loanTrialReq);

    @ApiOperation("轻资产借款试算")
    @PostMapping(value = "/lightLoanTrial")
    LoanTrialLightAssetResp lightLoanTrial(@Valid @RequestBody LoanTrialLightReq loanTrialLightReq);

    @ApiOperation("额外费用借款模拟试算")
    @PostMapping(value = "/loanExtraFeeTrial")
    public LoanExtraFeeTrialResp loanExtraFeeTrial(@Valid @RequestBody LoanExtraFeeTrialReq loanExtraFeeTrialReq);

}
