package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 14:35
 */
@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface NegotiateRepaymentFeignClient {
    @ApiOperation("协商还款试算(范围)")
    @RequestMapping(value = "/negotiateRepayment/trialAmount", method = RequestMethod.POST)
    NegotiateRepayTrialAmountResp negotiateRepayTrialAmount(@RequestBody NegotiateRepaymentTrialReq negotiateRepaymentTrialReq);

    @ApiOperation("协商还款试算(分期计划)")
    @RequestMapping(value = "/negotiateRepayment/trialPlan", method = RequestMethod.POST)
    NegotiateRepayTrialResp negotiateRepayTrialPlan(@RequestBody NegotiateRepaymentTrialReq negotiateRepaymentTrialReq);

    @ApiOperation("协商还款申请")
    @RequestMapping(value = "/negotiateRepayment/apply", method = RequestMethod.POST)
    NegotiateRepayApplyResp negotiateRepayApply(@RequestBody NegotiateRepayApplyReq negotiateRepayApplyReq);

    @ApiOperation("协商还款确认")
    @RequestMapping(value = "/negotiateRepayment/confirm", method = RequestMethod.POST)
    NegotiateRepayConfirmResp negotiateRepayConfirm(@RequestBody NegotiateRepayConfirmReq negotiateRepayConfirmReq);

    @ApiOperation("协商还款取消")
    @RequestMapping(value = "/negotiateRepayment/cancel", method = RequestMethod.POST)
    NegotiateRepayCancelResp negotiateRepayCancel(@RequestBody NegotiateRepayCancelReq negotiateRepayCancelReq);

    @ApiOperation("协商还款记录查询")
    @RequestMapping(value = "/negotiateRepayment/query/record", method = RequestMethod.POST)
    NegotiateRepayQueryRecordResp negotiateRepayQueryRecord(@RequestBody NegotiateRepayQueryRecordReq queryRecordReq);

    @ApiOperation("协商还款批量取消")
    @RequestMapping(value = "/negotiateRepayment/batchCancel", method = RequestMethod.POST)
    NegotiateRepayBatchCancelResp negotiateRepayBatchCancel(@RequestBody NegotiateRepayBatchCancelReq negotiateRepayBatchCancelReq);


}
