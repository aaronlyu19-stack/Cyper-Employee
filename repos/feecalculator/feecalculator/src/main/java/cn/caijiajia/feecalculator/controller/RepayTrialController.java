package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RefundTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialResp;
import cn.caijiajia.feecalculator.service.repaytrial.RefundTrialService;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@Api(value = "还款试算接口")
public class RepayTrialController {

    @Autowired
    private RepayTrialService repayTrialService;

    @Autowired
    private RefundTrialService refundTrialService;

    /**
     * 还款试算
     *
     * @param repayTrialReq
     * @return
     */
    @RequestMapping(value = "/repayTrial", method = RequestMethod.POST)
    @ApiOperation(value = "还款试算接口")
    public RepayTrialResp repayTrial(@Valid @RequestBody RepayTrialReq repayTrialReq) {
        return repayTrialService.repayTrial(repayTrialReq);
    }

    /**
     * 还款试算
     *
     * @param repaymentTrialReq
     * @return
     */
    @PostMapping(value = "/repaymentTrial")
    @ApiOperation(value = "还款试算接口")
    public RepaymentTrialResp repaymentTrial(@Valid @RequestBody RepaymentTrialReq repaymentTrialReq) {
        return repayTrialService.repaymentTrial(repaymentTrialReq);
    }

    /**
     * 入账试算
     *
     * @param incomeTrialReq
     * @return
     */
    @PostMapping(value = "/repayIncomeTrial")
    @ApiOperation(value = "入账试算接口")
    public IncomeTrialResp incomeTrial(@Valid @RequestBody IncomeTrialReq incomeTrialReq){
        return repayTrialService.incomeTrial(incomeTrialReq);
    }

    /**
     * 【废弃】
     * @param refundTrialReq
     * @return
     */
    @Deprecated
    @PostMapping(value = "/refundTrial")
    @ApiOperation(value = "退款试算")
    public RefundTrialResp refundTrial(@RequestBody RefundTrialReq refundTrialReq){
        return refundTrialService.refundTrial(refundTrialReq);
    }

}
