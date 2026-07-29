package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.OnlineBankStatementQueryResp;
import cn.caijiajia.accountingoperation.common.resp.OperatorLogQueryResp;
import cn.caijiajia.accountingoperation.common.resp.ReconciliationRecordQueryResp;
import cn.caijiajia.accountingoperation.common.resp.SubmitUploadResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AOReconciliationFeignClient {

    @PostMapping("/reconciliation/queryReconciliationRecords")
    ReconciliationRecordQueryResp queryReconciliationRecords(@Valid @RequestBody ReconciliationRecordQueryReq queryReq);

    @PostMapping(value = "/reconciliation/uploadOnlineBankStatements",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void uploadOnlineBankStatements(@RequestPart("file") MultipartFile multipartFile ,
                                           @Valid @NotBlank(message = "对账号不能为空！")
                                           @RequestParam("reconciliationNo") String reconciliationNo);

    @PostMapping("/reconciliation/queryOnlineBankStatements")
    OnlineBankStatementQueryResp queryOnlineBankStatements(@Valid @RequestBody OnlineBankStatementQueryReq queryReq);

    @PostMapping("/reconciliation/deleteOnlineBankStatements")
    void deleteOnlineBankStatements(@RequestBody OnlineBankStatementDeleteReq queryReq);

    @PostMapping("/reconciliation/submitUploadOnlineBankStatements")
    SubmitUploadResp submitUploadOnlineBankStatements(@Valid @RequestBody SubmitUploadReq submitUploadReq);

    @PostMapping("/reconciliation/clearReconciliationResult")
    void clearReconciliationResult(@Valid @RequestBody ClearReconciliationResultReq clearResultReq);

    @PostMapping("/reconciliation/queryOperatorLog")
    List<OperatorLogQueryResp> queryOperatorLog(@Valid @RequestBody OperatorLogQueryReq  operatorLogQueryReq);

    @PostMapping("/reconciliation/executeCorporateReconciliation")
    void executeCorporateReconciliation(@Valid @RequestBody ExecuteReconciliationReq  executeReconciliationReq);

}
