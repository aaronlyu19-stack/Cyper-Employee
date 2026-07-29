package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.*;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * Date:2019/1/8
 * Time:下午6:02
 */
@Api(description = "线下还款")
@RestController
public class OfflineRepayController {
    @Autowired
    private OfflineRepayService offlineRepayService;

    /**
     * 历史查询工单
     *
     * @param req
     * @return
     */
    @ApiOperation("历史查询工单")
    @RequestMapping(value = "/offlineRepay/getWorkOrder", method = RequestMethod.POST)
    public OfflineRepayWorkOrderResp getWorkOrder(@RequestBody OfflineRepayWorkOrderReq req) {
        return offlineRepayService.getWorkOrder(req);
    }

    /**
     * 挂销账:获取工单金额
     *
     * @param workOrderNo
     * @return
     */
    @ApiOperation("挂销账:获取工单金额")
    @RequestMapping(value = "/offlineRepay/getWorkOrder/{workOrderNo}", method = RequestMethod.GET)
    public WorkOrderResp getWorkOrder(@PathVariable String workOrderNo) {
        return offlineRepayService.getWorkOrderByWorkOrderNo(workOrderNo);
    }

    /**
     * 查询工单详情
     *
     * @param workOrderNo
     * @return
     */
    @ApiOperation("查询工单详情")
    @RequestMapping(value = "/offlineRepay/workOrderDetail/{workOrderNo}", method = RequestMethod.GET)
    public WorkOrderDetailResp getWorkOrderDetail(@PathVariable String workOrderNo) {
        return offlineRepayService.getWorkOrderDetail(workOrderNo);
    }

    /**
     * 暂时未使用接口
     *
     * @param workOrderNo
     * @return
     */
    @ApiOperation("")
    @RequestMapping(value = "/offlineRepay/auditWorkOrder", method = RequestMethod.GET)
    public AuditWorkOrderResp getAuditWorkOrder(String workOrderNo) {
        return offlineRepayService.getAuditWorkOrder(workOrderNo);
    }

    /**
     * 获取分期计划
     *
     * @param req 请求参数
     * @return StageOrderNoByUidResp
     */
    @ApiOperation("获取分期计划")
    @RequestMapping(value = "/getStageOrderNoByUid", method = RequestMethod.POST)
    public StageOrderNoByUidResp getStageOrderNoByUid(@RequestBody StageOrderNoByUidReq req) {
        return offlineRepayService.getStageOrderNoByUid(req);
    }

    /**
     * 提交工单
     *
     * @param req
     */
    @ApiOperation("提交工单")
    @RequestMapping(value = "/getReceiptHandleObject", method = RequestMethod.POST)
    public void getReceiptHandleObject(@RequestBody @Valid ReceiptHandleReq req) {
        req.checkParameter();
        offlineRepayService.routeStartWorkOrderChoice(req);
    }

    /**
     * 审核工单
     *
     * @param req 审核工单请求
     */
    @ApiOperation("审核工单")
    @RequestMapping(value = "/offlineRepay/approveWorkOrder", method = RequestMethod.POST)
    public void approveWorkOrder(@RequestBody WorkOrderReq req) {
        offlineRepayService.routeApproveWorkOrderChoice(req);
    }

    /**
     * 工单预校验
     *
     * @param req 工单预校验
     */
    @ApiOperation("工单预校验")
    @PostMapping("/offlineRepay/checkWorkOrder")
    public void checkWorkOrder(@RequestBody WorkOrderReq req) {
        offlineRepayService.offlineRepayApproveCheck(req);
    }

    /**
     * 踢退工单
     *
     * @param req
     */
    @ApiOperation("踢退工单")
    @RequestMapping(value = "/offlineRepay/rejectWorkOrder", method = RequestMethod.POST)
    public void rejectWorkOrder(@RequestBody WorkOrderReq req) {
        offlineRepayService.routeRejectWorkOrderChoice(req);
    }

    /**
     * 关闭工单
     *
     * @param req
     */
    @ApiOperation("关闭工单")
    @RequestMapping(value = "/offlineRepay/close", method = RequestMethod.POST)
    public void closeOrder(@RequestBody WorkOrderReq req) {
//        offlineRepayService.close(req);
    }

    /**
     * flowplus新工单系统
     * 工单系统结案状态包括：审核通过、踢退、过期
     *
     * @param callbackFlowplusReq req
     */
    @ApiModelProperty("工单结案结果回调")
    @RequestMapping(value = "/offlineRepay/callback", method = RequestMethod.POST)
    public void callback(@RequestBody CallbackFlowplusReq callbackFlowplusReq) {
        offlineRepayService.callback(callbackFlowplusReq);
    }


    /**
     * 获取任务详情
     *
     * @param workOrderNo
     * @return
     */
    @ApiOperation("获取任务详情")
    @RequestMapping(value = "/getCreateObject", method = RequestMethod.GET)
    public OfflineReceiptHandleResp getCreateObject(@RequestParam("workOrderNo") String workOrderNo) {
        return offlineRepayService.getCreateObjectByWorkOrderNo(workOrderNo);
    }

    /**
     * 不允许部分还款的资金方（配置项）
     *
     * @return
     */
    @ApiOperation("不允许部分还款的资金方")
    @RequestMapping(value = "/offlineRepay/getNeedRepayBankList", method = RequestMethod.GET)
    public NeedRepayBankListResp getNeedRepayBankList() {
        return offlineRepayService.getNeedRepayBankList();
    }

    /**
     * 一个图片调用一次接口
     *
     * @param multipartFile
     * @return
     */
    @ApiOperation("上传图片")
    @PostMapping(value = "/uploadFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadFile(@RequestPart(value = "file") MultipartFile multipartFile) {
        return offlineRepayService.singleUploadFile(multipartFile);
    }

    /**
     * 下载图片
     *
     * @param path
     * @param response
     * @throws Exception
     */
    @ApiOperation("图片下载")
    @RequestMapping(value = "/getImages", method = RequestMethod.GET)
    public void getImages(@RequestParam(value = "path") String path, HttpServletResponse response) throws Exception {
        offlineRepayService.getImages(path, response);
    }

    /**
     * 入账日志
     *
     * @param workOrderNo
     * @return
     */
    @ApiOperation("获取入账日志")
    @RequestMapping(value = "/enterAmountLog", method = RequestMethod.GET)
    public EnterAmountLogResp getEnterAmountLog(@RequestParam(value = "workOrderNo") String workOrderNo, @RequestParam(value = "bankSerial") String bankSerial) {
        return offlineRepayService.getEnterAmountLog(workOrderNo, bankSerial);
    }

    /**
     * 线下还款试算调用人工扣款试算
     *
     * @param
     * @return
     */
    @ApiOperation("线下还款试算")
    @RequestMapping(value = "/offlineRepay/trial", method = RequestMethod.POST)
    public OfflineRepayTrialResp getOfflineRepayTrial(@RequestBody OfflineRepayTrialReq offlineRepayTrialReq) {
        return offlineRepayService.getOfflineRepayTrial(offlineRepayTrialReq);
    }

    /**
     * 线下还款走bpm工单审批
     *
     * @param
     * @return
     */
    @ApiOperation("线下还款走bpm工单审批")
    @RequestMapping(value = "/offlineRepay/bpmWorkOrderApprove", method = RequestMethod.POST)
    public void bpmWorkOrderApprove(@RequestBody OfflineBpmWorkOrderApproveReq bpmWorkOrderApproveReq) {
        offlineRepayService.bpmWorkOrderApprove(bpmWorkOrderApproveReq);
    }

    @ApiOperation("台账获取线下还款的挂帐和分期的入账信息")
    @RequestMapping(value = "/offlineRepay/getPlanIncomeInfo", method = RequestMethod.POST)
    public GetPlanIncomeInfoResp getPlanIncomeInfo(@RequestBody GetPlanIncomeInfoReq planIncomeInfoReq) {
        return offlineRepayService.getPlanIncomeInfo(planIncomeInfoReq);
    }
}
