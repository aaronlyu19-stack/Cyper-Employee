package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendingTrialResp;
import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.service.lendtrial.LendTrialService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
public class LendTrialController {

    @Autowired
    private LendTrialService lendTrialService;

    @ApiOperation("试算")
    @RequestMapping(value = "/lendTrial", method = RequestMethod.POST)
    public LendingTrialResp getLendTrial(@Valid @RequestBody LendingTrialReq lendingTrialReq) {
        return lendTrialService.getLendTrialResps(lendingTrialReq);
    }

    @ApiOperation("根据分期计划计算名义、实际年化费率")
    @PostMapping("/calc/plan/irr")
    public CalcPlanIrrResp calcPlanIRR(@Valid @RequestBody List<StagePlanBo> stagePlanBos){
        return lendTrialService.calcPlanIRR(stagePlanBos);
    }

}
