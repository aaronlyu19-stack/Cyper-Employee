package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.service.negotiateRepayment.NegotiateRepayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 09:54
 */
@Api(value = "/negotiateRepayment", description = "客户维度调账")
@RestController
@RequestMapping("/negotiateRepayment")
public class NegotiateRepaymentController {

    @Resource
    private NegotiateRepayService negotiateRepayService;

    @ApiOperation("协商还款试算(范围)")
    @RequestMapping(value = "/trialAmount", method = RequestMethod.POST)
    public NegotiateRepayTrialAmountResp negotiateRepayTrialAmount(@RequestBody NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        return negotiateRepayService.negotiateRepayTrialAmount(negotiateRepaymentTrialReq);
    }

    @ApiOperation("协商还款试算(分期计划)")
    @RequestMapping(value = "/trialPlan", method = RequestMethod.POST)
    public NegotiateRepayTrialResp negotiateRepayTrialPlan(@RequestBody NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        return negotiateRepayService.negotiateRepayTrial(negotiateRepaymentTrialReq);
    }

    @ApiOperation("协商还款申请")
    @RequestMapping(value = "/apply", method = RequestMethod.POST)
    public NegotiateRepayApplyResp negotiateRepayApply(@RequestBody NegotiateRepayApplyReq negotiateRepayApplyReq) {
        return negotiateRepayService.negotiateRepayApply(negotiateRepayApplyReq);
    }

    @ApiOperation("协商还款确认")
    @RequestMapping(value = "/confirm", method = RequestMethod.POST)
    public NegotiateRepayConfirmResp negotiateRepayConfirm(@RequestBody NegotiateRepayConfirmReq negotiateRepayConfirmReq) {
        return negotiateRepayService.negotiateRepayConfirm(negotiateRepayConfirmReq);
    }

    @ApiOperation("协商还款取消")
    @RequestMapping(value = "/cancel", method = RequestMethod.POST)
    public NegotiateRepayCancelResp negotiateRepayCancel(@RequestBody NegotiateRepayCancelReq negotiateRepayCancelReq) {
        return negotiateRepayService.negotiateRepayCancel(negotiateRepayCancelReq);
    }

    @ApiOperation("协商还款记录查询")
    @RequestMapping(value = "/query/record", method = RequestMethod.POST)
    public NegotiateRepayQueryRecordResp negotiateRepayQueryRecord(@RequestBody NegotiateRepayQueryRecordReq queryRecordReq) {
        return negotiateRepayService.negotiateRepayQueryRecord(queryRecordReq);
    }

    @ApiOperation("协商还款批量取消")
    @RequestMapping(value = "/batchCancel", method = RequestMethod.POST)
    public NegotiateRepayBatchCancelResp negotiateRepayBatchCancel(@RequestBody NegotiateRepayBatchCancelReq negotiateRepayBatchCancelReq) {
        return negotiateRepayService.negotiateRepayBatchCancel(negotiateRepayBatchCancelReq);
    }


}
