package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.OnlineBankStatementQueryResp;
import cn.caijiajia.accountingoperation.common.resp.OperatorLogQueryResp;
import cn.caijiajia.accountingoperation.common.resp.ReconciliationRecordQueryResp;
import cn.caijiajia.accountingoperation.common.resp.SubmitUploadResp;
import cn.caijiajia.accountingoperation.service.ReconciliationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.util.List;

@RestController
@Slf4j
@Api(value = "挂销帐对账")
@RequestMapping("/reconciliation")
public class ReconciliationController {

    @Autowired
    private ReconciliationService reconciliationService;

    @ApiOperation(value = "对账记录查询接口")
    @RequestMapping(value = "/queryReconciliationRecords", method = RequestMethod.POST)
    public ReconciliationRecordQueryResp queryReconciliationRecords(@Valid @RequestBody ReconciliationRecordQueryReq queryReq) {
        return reconciliationService.queryReconciliationRecords(queryReq);
    }

    @ApiOperation(value = "上传网银流水接口")
    @PostMapping(value = "/uploadOnlineBankStatements",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void uploadOnlineBankStatements(@RequestPart("file") MultipartFile multipartFile ,
                                                                    @Valid @NotBlank(message = "对账号不能为空！")
                                                                    @RequestParam("reconciliationNo") String reconciliationNo) throws IOException {
        reconciliationService.uploadOnlineBankStatements(multipartFile,reconciliationNo);
    }

    @ApiOperation(value = "查询上传网银记录的校验结果")
    @RequestMapping(value = "/queryOnlineBankStatements", method = RequestMethod.POST)
    public OnlineBankStatementQueryResp queryOnlineBankStatements(@Valid @RequestBody OnlineBankStatementQueryReq queryReq) {
        return reconciliationService.queryOnlineBankStatements(queryReq);
    }

    @ApiOperation(value = "删除上传的网银记录")
    @RequestMapping(value = "/deleteOnlineBankStatements", method = RequestMethod.POST)
    public void deleteOnlineBankStatements(@RequestBody OnlineBankStatementDeleteReq queryReq) {
        reconciliationService.deleteOnlineBankStatements(queryReq);
    }

    @ApiOperation(value = "上传网银流水确认接口")
    @RequestMapping(value = "/submitUploadOnlineBankStatements", method = RequestMethod.POST)
    public SubmitUploadResp submitUploadOnlineBankStatements(@Valid @RequestBody SubmitUploadReq submitUploadReq) {
        return reconciliationService.submitUploadOnlineBankStatements(submitUploadReq);
    }

    @ApiOperation(value = "清批重跑")
    @RequestMapping(value = "/clearReconciliationResult", method = RequestMethod.POST)
    public void clearReconciliationResult(@Valid @RequestBody ClearReconciliationResultReq clearResultReq) {
         reconciliationService.clearReconciliationResult(clearResultReq);
    }

    @ApiOperation(value = "查询操作日志")
    @RequestMapping(value = "/queryOperatorLog", method = RequestMethod.POST)
    public List<OperatorLogQueryResp> queryOperatorLog(@Valid @RequestBody OperatorLogQueryReq  operatorLogQueryReq) {
        return reconciliationService.queryOperatorLog(operatorLogQueryReq);
    }

    @ApiOperation(value = "执行对公对账")
    @RequestMapping(value = "/executeCorporateReconciliation", method = RequestMethod.POST)
    public void executeCorporateReconciliation(@Valid @RequestBody ExecuteReconciliationReq  executeReconciliationReq) {
        reconciliationService.executeCorporateReconciliation(executeReconciliationReq);
    }
}
