package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.offlinerepay.OfflineBpmWorkOrderApproveReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.OfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.ReceiptHandleReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.StageOrderNoByUidReq;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.NeedRepayBankListResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineReceiptHandleResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineRepayTrialResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.StageOrderNoByUidResp;

import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AOOfflineRepayFeignClient {

    @RequestMapping(value = "/getStageOrderNoByUid", method = RequestMethod.POST)
    StageOrderNoByUidResp getStageOrderNoByUid(@RequestBody StageOrderNoByUidReq req);

    @ApiOperation("不允许部分还款的资金方")
    @RequestMapping(value = "/offlineRepay/getNeedRepayBankList", method = RequestMethod.GET)
    NeedRepayBankListResp getNeedRepayBankList();

    @ApiOperation("线下还款试算")
    @RequestMapping(value = "/offlineRepay/trial", method = RequestMethod.POST)
    OfflineRepayTrialResp getOfflineRepayTrial(@RequestBody OfflineRepayTrialReq offlineRepayTrialReq);

    @ApiOperation("上传图片")
    @PostMapping(value = "/uploadFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    String uploadFile(@RequestPart(value = "file") MultipartFile multipartFile);

    @ApiOperation("获取图片")
    @GetMapping(value = "/getImages", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    feign.Response getImages(@RequestParam(value = "path") String path);

    @ApiOperation("提交工单")
    @RequestMapping(value = "/getReceiptHandleObject", method = RequestMethod.POST)
    void getReceiptHandleObject(@RequestBody @Valid ReceiptHandleReq req);

    @ApiOperation("线下还款走bpm工单审批")
    @RequestMapping(value = "/offlineRepay/bpmWorkOrderApprove", method = RequestMethod.POST)
    void bpmWorkOrderApprove(@RequestBody OfflineBpmWorkOrderApproveReq bpmWorkOrderApproveReq);

    @ApiOperation("获取任务详情")
    @RequestMapping(value = "/getCreateObject", method = RequestMethod.GET)
    OfflineReceiptHandleResp getCreateObject(@RequestParam("workOrderNo") String workOrderNo);
}