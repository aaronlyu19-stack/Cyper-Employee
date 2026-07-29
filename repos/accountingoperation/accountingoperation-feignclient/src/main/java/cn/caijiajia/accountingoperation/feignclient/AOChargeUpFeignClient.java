package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.*;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AOChargeUpFeignClient {

    @RequestMapping(value = "/chargeUp/chargeUpLogs", method = RequestMethod.POST)
    ChargeUpLogsResp chargeUpLogs(@RequestBody @Valid ChargeUpLogsReq chargeUpLogsReq);

    @RequestMapping(value = "/chargeUp/configs", method = RequestMethod.GET)
    Object configs(@RequestParam("specialFlag") Boolean specialFlag);

    @ApiOperation("下载模板")
    @RequestMapping(value = "/chargeUp/downloadTemplate", method = RequestMethod.GET)
    void downloadTemplate(HttpServletResponse response);

    @ApiOperation("上传Excel文件")
    @PostMapping(value = "/chargeUp/uploadAndSaveFile",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    UploadAndSaveFileResp uploadAndSaveFile(@RequestPart("file") MultipartFile multipartFile);

    @ApiOperation("删除挂账记录")
    @RequestMapping(value = "/chargeUp/deleteChargeUpRecord", method = RequestMethod.POST)
    void deleteRecords(@RequestBody @Valid DeleteRecordReq deleteRecordReq);


    @ApiOperation("取消本次挂账操作")
    @RequestMapping(value = "/chargeUp/cancelChargeUpRecord", method = RequestMethod.POST)
    void cancelChargeUp(@RequestBody @Valid CancelChargeUpReq cancelChargeUpReq);

    @ApiOperation("分页获取临时挂账表数据")
    @RequestMapping(value = "/chargeUp/chargeUpPendingByPage", method = RequestMethod.GET)
    GetPendingByPageResp getPendingByPage(@Valid GetPendingByPageReq getPendingByPageReq);

    @ApiOperation("挂账操作")
    @RequestMapping(value = "/chargeUp/startChargeUpWorkOrder", method = RequestMethod.POST)
    void startChargeUpWorkOrder(@RequestBody @Valid ConfirmChargeUpReq confirmChargeUpReq);

    @ApiOperation("获取挂帐工单详情")
    @RequestMapping(value = "/chargeUp/queryWorkOrderDetail", method = RequestMethod.GET)
    ChargeUpWorkOrderDetailResp queryWorkOrderDetail(@RequestParam("workOrderNo") @ApiParam("工单号")
                                                     @NotBlank(message = "工单号不能为空！") String workOrderNo);

    @ApiOperation("复核操作")
    @RequestMapping(value = "/chargeUp/reviewChargeUpData", method = RequestMethod.POST)
    ReviewChargeUpDataResp reviewChargeUpData(@RequestBody @Valid ReviewChargeUpDataReq reviewChargeUpDataReq);

    @ApiOperation("挂账走bpm工单审批")
    @RequestMapping(value = "/chargeUp/bpmWorkOrderApprove", method = RequestMethod.POST)
    void bpmWorkOrderApprove(@RequestBody ChargeUpBpmWorkOrderApproveReq bpmWorkOrderApproveReq);

    @ApiOperation("线上自动挂账")
    @RequestMapping(value = "/chargeUp/autoChargeUpOnline", method = RequestMethod.POST)
    void autoChargeUpOnline(@RequestBody List<AutoChargeUpOnlineReq> autoChargeUpList);

    @ApiOperation("神灯挂帐差异处理")
    @RequestMapping(value = "/chargeUp/autoChargeUpSubmit", method = RequestMethod.POST)
    void autoChargeUpSubmit(@RequestBody List<SdRefundChargeUpSubmitReq> autoChargeUpList);
}

