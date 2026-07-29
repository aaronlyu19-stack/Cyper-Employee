package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustWorkOrderReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.CheckAdjustUpMoreThanTotalDownAmountResp;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.GetOrderAndUserInfoResp;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * date 2019/6/5
 * time 下午7:16
 *
 * @author lilongsheng
 */
@Api(value = "/accountAdjust",description = "账务调整")
@RestController
@RequestMapping("/accountAdjust")
public class AccountAdjustController {

    @Autowired
    private AccountAdjustService accountAdjustService;

    @ApiOperation("通过订单号查询")
    @RequestMapping(value = "/getStagePlanInfoByOrderNo", method = RequestMethod.GET)
    public GetOrderAndUserInfoResp getStagePlanInfoByOrderNo(@ApiParam(value = "订单号", required = true)
                                                             @NotBlank(message = "订单号不能为空") @Valid
                                                             @RequestParam("stageOrderNo") String stageOrderNo) {
        return accountAdjustService.getStagePlanInfo(stageOrderNo);
    }

    /**
     * 废弃，参考新的接口：reserveAccountAdjustTrial
     * @param accountAdjustTrialReq
     * @return
     */
    @Deprecated
    @ApiOperation("发起调账试算")
    @RequestMapping(value = "/trialCalculation", method = RequestMethod.POST)
    public AdjustOrderCalculateResp trialCalculation(@RequestBody @Valid AccountAdjustTrialReq accountAdjustTrialReq) {
        // 调账试算接口需要添加维度字段，（分期维度调账-横向调减，需要佳琪配合，算费接口调整，只支持单订单。）
        // 不再使用 参见 cn.caijiajia.accountingoperation.controller.AccountAdjustReserveController.reserveAccountAdjustTrial
        return accountAdjustService.trialCalculation(accountAdjustTrialReq);
    }
    @ApiOperation("发起调账工单")
    @RequestMapping(value = "/startWorkOrder", method = RequestMethod.POST)
    public void startWorkOrder(@RequestBody @Valid AccountAdjustWorkOrderReq workOrderReq) {
        accountAdjustService.startWorkOrder(workOrderReq);
    }

    /*@ApiOperation("获取任务号详情")
    @RequestMapping(value = "/getWorkOrderDetail", method = RequestMethod.GET)
    public AccountAdjustDetailResp getWorkOrderDetail(@ApiParam(value = "任务号",required = true)
                                                          @RequestParam("taskNo")
                                                          @NotBlank(message = "任务号不能为空！") String taskNo) {
        return accountAdjustService.getWorkOrderDetail(taskNo);
    }*/

    @ApiOperation("审核处理")
    @RequestMapping(value = "/approveWorkOrder", method = RequestMethod.POST)
    public void approveWorkOrder(@RequestBody AccountAdjustReq accountAdjustReq) {
        accountAdjustService.approveWorkOrder(accountAdjustReq);
    }

    @ApiOperation("账务调整页面下拉框使用")
    @RequestMapping(value = "/dropDownConfig", method = RequestMethod.GET)
    public JSONObject getDropDownConfig() {
        return accountAdjustService.getDropDownConfig();
    }

    @ApiOperation("账务调整回调接口")
    @RequestMapping(value = "/callback", method = RequestMethod.POST)
    public void callback(@RequestBody CallbackFlowplusReq callbackFlowplusReq) {
        accountAdjustService.callback(callbackFlowplusReq);
    }

    @ApiOperation("调账bpm审批通时进行校验")
    @RequestMapping(value = "/bpmApprovedCheck", method = RequestMethod.GET)
    public CheckAdjustUpMoreThanTotalDownAmountResp bpmApprovedCheck( @ApiParam(value = "bpm任务号", required = true)
                                                                          @Valid @NotBlank(message = "任务号不能为空!")
                                                                          @RequestParam("taskNo") String taskNo) {
        return accountAdjustService.bpmApprovedCheck(taskNo);
    }

    @ApiOperation("上传文件")
    @PostMapping(value = "/uploadFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadFile(@RequestPart(value = "file") MultipartFile multipartFile) {
        return accountAdjustService.uploadFile(multipartFile);
    }
}
