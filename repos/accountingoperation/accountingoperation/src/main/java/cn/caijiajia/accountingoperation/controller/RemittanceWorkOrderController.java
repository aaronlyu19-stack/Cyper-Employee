package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.GetPendingByPageReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.RemittanceBpmApproveReq;
import cn.caijiajia.accountingoperation.common.req.remittance.*;
import cn.caijiajia.accountingoperation.common.resp.remittance.ConfirmRemittanceOrderInfoResp;
import cn.caijiajia.accountingoperation.common.resp.remittance.RemittanceOrderResp;
import cn.caijiajia.accountingoperation.common.resp.remittance.TaskInfoResp;
import cn.caijiajia.accountingoperation.service.remittance.RemittanceService;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import feign.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * date 2019/8/20
 * time 下午2:22
 *
 * @author lilongsheng
 */
@Api(description = "退汇工单")
@RestController
public class RemittanceWorkOrderController {

    @Autowired
    private RemittanceService remittanceService;

    @ApiOperation("单笔退汇订单查询")
    @RequestMapping(value = "/singleQueryOrder", method = RequestMethod.POST)
    public RemittanceOrderResp singleQueryOrder(@RequestBody SingleQueryOrderReq singleQueryOrderReq) {
        return remittanceService.singleQueryOrder(singleQueryOrderReq);
    }

    @ApiOperation("下载模板")
    @RequestMapping(value = "/downloadTemplate", method = RequestMethod.GET)
    public void downloadTemplate(HttpServletResponse response) {
        remittanceService.downloadTemplate(response);
    }

    @ApiOperation("上传Excel文件")
    @RequestMapping(value = "/uploadAndSaveFile/{bank}", method = RequestMethod.POST)
    public String uploadAndSaveFile(@RequestParam("file") MultipartFile multipartFile, @PathVariable("bank") String bank) {
        return remittanceService.uploadAndSaveFile(multipartFile, bank);
    }

    @ApiOperation("删除退汇订单记录")
    @RequestMapping(value = "/deleteOrderInfo", method = RequestMethod.POST)
    public void deleteRecords(@RequestBody @Valid DeleteOrderInfoReq deleteOrderInfoReq) {
        remittanceService.deleteOrderInfo(deleteOrderInfoReq);
    }

    @ApiOperation("取消本次退汇操作")
    @RequestMapping(value = "/cancelRemittance", method = RequestMethod.POST)
    public void cancelRemittance(@RequestBody @Valid CancelRemittanceReq cancelChargeUpReq) {
        remittanceService.cancelRemittance(cancelChargeUpReq);
    }

    @ApiOperation("分页获取临时退汇表数据")
    @RequestMapping(value = "/remittancePendingByPage", method = RequestMethod.POST)
    public RemittanceOrderResp getRemittancePendingByPage(@RequestBody @Valid GetPendingByPageReq getPendingByPageReq) {
        return remittanceService.getRemittancePendingByPage(getPendingByPageReq);
    }

    @ApiOperation("确认退汇订单操作")
    @RequestMapping(value = "/confirmRemittanceOrderInfo", method = RequestMethod.POST)
    public ConfirmRemittanceOrderInfoResp confirmRemittanceOrderInfo(@RequestBody @Valid ConfirmRemittanceOrderInfoReq confirmRemittanceOrderInfoReq) {
        return remittanceService.confirmRemittanceOrderInfo(confirmRemittanceOrderInfoReq);
    }

    @ApiOperation("退汇工单凭证附件上传接口")
    @RequestMapping(value = "/updloadAttachment", method = RequestMethod.POST)
    public JSON upload(@RequestParam("file") MultipartFile file) {
        return remittanceService.uploadAttachment(file);
    }

    @ApiOperation("退汇工单凭证附件下载接口")
    @RequestMapping(value = "/download/attachment/{path}", method = RequestMethod.GET)
    public ResponseEntity download(@PathVariable String path) {
        InputStream inputStream = null;

        try {
            // feign文件下载
            Response response = remittanceService.downloadAttachment(path);
            Map<String, Collection<String>> headers = response.headers();
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach((key, values) -> {
                List<String> headerValuse = Lists.newLinkedList();
                headerValuse.addAll(values);
                httpHeaders.put(key, headerValuse);
            });
            Response.Body body = response.body();
            inputStream = body.asInputStream();
            byte[] b = new byte[inputStream.available()];
            inputStream.read(b);
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .headers(httpHeaders)
                    .body(b);
        } catch (IOException e) {
            throw new CjjClientException(12001, "下载文件出现异常");
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @ApiOperation("发起退汇工单")
    @RequestMapping(value = "/preStartWorkOrder", method = RequestMethod.POST)
    public void preStartWorkOrder(@RequestBody RemittanceStartReq remittanceStartReq) {
        remittanceService.preStartWorkOrder(remittanceStartReq);
    }

    @ApiOperation("审核处理")
    @RequestMapping(value = "/approveWorkOrder", method = RequestMethod.POST)
    public void approveWorkOrder(@RequestBody RemittanceWorkOrderReq remittanceWorkOrderReq) {
        remittanceService.approveWorkOrder(remittanceWorkOrderReq);
    }

    @ApiOperation("踢退处理")
    @RequestMapping(value = "/rejectWorkOrder", method = RequestMethod.POST)
    public void rejectWorkOrder(@RequestBody RemittanceWorkOrderReq remittanceWorkOrderReq) {
        remittanceService.rejectWorkOrder(remittanceWorkOrderReq);
    }

    @ApiOperation("退汇工单回调接口")
    @RequestMapping(value = "/callback", method = RequestMethod.POST)
    public void callback(@RequestBody CallbackFlowplusReq callbackFlowplusReq) {
        remittanceService.callback(callbackFlowplusReq);
    }

    @ApiOperation("退汇工单查询")
    @RequestMapping(value = "/remittanceWorkOrder", method = RequestMethod.POST)
    public TaskInfoResp queryRemittanceWorkOrder(@RequestBody QueryWorkOrderReq queryWorkOrderReq) {
        return remittanceService.queryRemittanceWorkOrder(queryWorkOrderReq);
    }

    @ApiOperation("退汇工单下拉框及配置汇总")
    @RequestMapping(value = "/remittanceConfig", method = RequestMethod.GET)
    public JSONObject queryRemittanceWorkOrder() {
        return remittanceService.getRemittanceConfig();
    }

    @ApiOperation("退汇工单bpm审批接口")
    @RequestMapping(value = "/remittanceWorkOrderBpmApprove", method = RequestMethod.POST)
    public void remittanceWorkOrderBpmApprove(@RequestBody RemittanceBpmApproveReq req) {
        remittanceService.remittanceWorkOrderBpmApprove(req);
    }

    @ApiOperation("退汇工单校验分期是否有出让或者待出让")
    @RequestMapping(value = "/remittance/approval/check", method = RequestMethod.POST)
    public boolean checkSoldOrPreSoldStatus(@RequestBody RemittanceBpmApproveReq req) {
       return remittanceService.checkSoldOrPreSoldStatus(req);
    }
}
