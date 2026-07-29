package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.RepayReverseBpmApproveReq;
import cn.caijiajia.accountingoperation.common.resp.GetRepayReverseWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.RepayReverseWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.RepayReverseWorkOrderWithUidResp;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

/**
 * @author LiLinZhi
 * @date 2018-05-08 上午10:06
 * <p>
 * 还款冲销
 */
@RestController
@RequestMapping("/repayReverse")
public class RepayReverseController {

    @Autowired
    private RepayReverseService repayReverseService;

    /**
     * 分新老逻辑
     * 查询入账交易信息
     *
     * @param incomeTradeQueryReq the req
     */
    @ApiOperation("查询入账交易信息")
    @RequestMapping(value = "/incomeTrade", method = RequestMethod.POST)
    public RepayReverseWorkOrderWithUidResp getIncomeTradeInfo(@Valid @RequestBody IncomeTradeQueryReq incomeTradeQueryReq) {
        return repayReverseService.getIncomeTradeInfo(incomeTradeQueryReq);
    }

    /**
     * 分新老逻辑
     * 提交还款冲销工单
     */
    @ApiOperation("提交还款冲销工单")
    @RequestMapping(value = "/workOrders", method = RequestMethod.POST)
    public void submitRepayReverseWorkOrder(@RequestBody @Valid SubmitReverseWorkOrderReq req) {
            repayReverseService.startWrokOrder(req);
    }

    /**
     * 重新提交还款冲销工单
     */
    @ApiOperation("重新提交还款冲销工单")
    @RequestMapping(value = "/workOrders/reSubmit", method = RequestMethod.POST)
    public void reSubmitRepayReverseWorkOrder(@RequestBody @Valid ReSubmitReverseWorkOrderReq req) {
        repayReverseService.reSubmitWorkOrder(req);
    }

    /**
     * 获取还款冲销工单 给的是一个 page 方便前端用
     *
     * @param req the req with page
     */
    @ApiOperation("获取还款冲销工单")
    @RequestMapping(value = "/workOrders", method = RequestMethod.GET)
    public RepayReverseWorkOrderResp getRepayReverseWorkOrder(@Valid GetWorkOrderRepayReverseReq req) {
        return repayReverseService.getRepayReverseWorkOrder(req);
    }

    /**
     * 用还款冲销工单号查信息
     * 任务详情
     *
     * @param orderNo 工单号
     */
    @ApiOperation("冲销工单详情")
    @RequestMapping(value = "/workOrders/{orderNo}", method = RequestMethod.GET)
    public GetRepayReverseWorkOrderResp getRepayReverseWorkOrder(@PathVariable("orderNo") String orderNo) {
        return repayReverseService.getRepayReverseWorkOrder(orderNo);
    }

    /**
     * 分新老逻辑
     * 审批拒绝
     */
    @ApiOperation("审批拒绝")
    @RequestMapping(value = "/rejectWorkOrder", method = RequestMethod.POST)
    public void rejectWorkOrder(@Valid @RequestBody WorkOrderForm form) {
        repayReverseService.rejectWorkOrder(form);
    }

    /**
     * 分新老逻辑
     * 审批通过
     */
    @ApiOperation("审批通过")
    @RequestMapping(value = "/approveWorkOrder", method = RequestMethod.POST)
    public void approveWorkOrder(@Valid @RequestBody WorkOrderForm form) {
        repayReverseService.approveWorkOrder(form);
    }

    @ApiOperation("还款冲销回调接口")
    @RequestMapping(value = "/callback", method = RequestMethod.POST)
    public void callback(@RequestBody CallbackFlowplusReq callbackFlowplusReq) {
        repayReverseService.callback(callbackFlowplusReq, ChargeSubTypeEnum.REPAY_REVERSE_WORK);

    }

    /**
     * 更新还款冲销工单到最后状态
     */
    @ApiOperation("更新还款冲销工单到最后状态")
    @RequestMapping(value = "/workOrders/final/{workOrder}", method = RequestMethod.GET)
    public void updateAdjustStatus(@PathVariable @NotEmpty @Valid String workOrder) {
        repayReverseService.updateAdjustStatus(workOrder);
    }

    @ApiOperation("冲销工单凭证附件上传接口")
    @RequestMapping(value = "/updloadAttachment", method = RequestMethod.POST)
    public JSON upload(@RequestParam("file") MultipartFile file) {
        return repayReverseService.uploadAttachment(file);
    }


    @ApiOperation("还款冲销工单走bpm审核接口")
    @RequestMapping(value = "/bpmWorkOrderApprove", method = RequestMethod.POST)
    public void repayReverseBpmWorkOrderApprove(@RequestBody RepayReverseBpmApproveReq repayReverseBpmApproveReq) {
        repayReverseService.repayReverseBpmWorkOrderApprove(repayReverseBpmApproveReq);
    }


    @ApiOperation("还款冲销工单走bpm审核预校验")
    @RequestMapping(value = "/approval/preCheck", method = RequestMethod.POST)
    public void approvalPreCheck(@RequestBody RepayReverseBpmApproveReq repayReverseBpmApproveReq) {
        repayReverseService.approvalPreCheck(repayReverseBpmApproveReq);
    }

    @ApiOperation("还款冲销工单走bpm审核预校验")
    @RequestMapping(value = "/approval/preCheckV2", method = RequestMethod.POST)
    public String approvalPreCheckV2(@RequestBody RepayReverseBpmApproveReq repayReverseBpmApproveReq) {
        return repayReverseService.approvalPreCheckV2(repayReverseBpmApproveReq);
    }

}
