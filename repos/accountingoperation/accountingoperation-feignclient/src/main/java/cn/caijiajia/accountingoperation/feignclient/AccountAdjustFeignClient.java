package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustWorkOrderReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.CheckAdjustUpMoreThanTotalDownAmountResp;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.GetOrderAndUserInfoResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AccountAdjustFeignClient {

    @ApiOperation("通过订单号查询")
    @RequestMapping(value = "/accountAdjust/getStagePlanInfoByOrderNo", method = RequestMethod.GET)
     GetOrderAndUserInfoResp getStagePlanInfoByOrderNo(@ApiParam(value = "订单号", required = true) @Valid
                                                       @NotBlank(message = "订单号不能为空") @RequestParam("stageOrderNo")
                                                               String stageOrderNo);

    @ApiOperation("发起调账试算")
    @RequestMapping(value = "/accountAdjust/trialCalculation", method = RequestMethod.POST)
    AdjustOrderCalculateResp trialCalculation(@RequestBody @Valid AccountAdjustTrialReq accountAdjustTrialReq);

    @ApiOperation("发起调账工单")
    @RequestMapping(value = "/accountAdjust/startWorkOrder", method = RequestMethod.POST)
    void startWorkOrder(@RequestBody @Valid AccountAdjustWorkOrderReq workOrderReq);

    @ApiOperation("调账bpm审批通时进行校验")
    @RequestMapping(value = "/accountAdjust/bpmApprovedCheck", method = RequestMethod.GET)
    CheckAdjustUpMoreThanTotalDownAmountResp bpmApprovedCheck( @ApiParam(value = "任务号", required = true) @Valid
                                                               @NotBlank(message = "任务号不能为空!") @RequestParam("taskNo")
                                                                       String taskNo);

    @ApiOperation("上传文件")
    @PostMapping(value = "/accountAdjust/uploadFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    String uploadFile(@RequestPart(value = "file") MultipartFile multipartFile);

}
