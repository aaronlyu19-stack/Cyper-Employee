package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.v2.req.negotiate.NegotiateTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.negotiate.NegotiateTrialResp;
import cn.caijiajia.feecalculator.service.v2.negotiate.NegotiateRepaymentService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author 1+7
 * @date 2023/11/23 下午3:39
 */
@RestController
public class NegotiateRepaymentController {

    @Autowired
    private NegotiateRepaymentService negotiateRepaymentService;

    @ApiOperation("协商还款申请试算")
    @PostMapping("/negotiateRepayment/trial")
    public NegotiateTrialResp negotiateTrialTrial(@Valid @RequestBody NegotiateTrialReq trialReq) {
        return negotiateRepaymentService.trial(trialReq);
    }

}
