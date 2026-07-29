package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.CertificateRecordQueryReq;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import cn.caijiajia.loancore.common.req.TnqLoanQueryReq;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.component.service.CertificateService;
import cn.caijiajia.loancore.component.service.LoanSyncService;
import cn.caijiajia.loancore.component.service.TnqQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <pre>
 * 订单相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Api(value = "借据")
@RestController
public class LoanController {

    @Autowired
    private TnqQueryService tnqQueryService;

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private LoanSyncService loanSyncService;

    /**
     * 放款成功借据查询
     *
     * @param req req
     * @return TnqLoanQueryResp
     */
    @ApiOperation(value = "放款成功借据查询")
    @PostMapping(value = "/tnq/lentLoanQuery", produces = "application/json;charset=UTF-8")
    public TnqLoanQueryResp lentLoanQuery(@Valid @RequestBody TnqLoanQueryReq req) {
        return tnqQueryService.tnqLentLoanQuery(req);
    }

    /**
     * 用户注销流程贷款摘要查询
     *
     * @param uid 用户UID
     * @return UserCancellationCheckResp
     */
    @ApiOperation(value = "用户注销流程贷款摘要查询")
    @GetMapping("/tnq/loanSummaryForCancellation")
    public UserCancellationCheckResp loanSummaryForCancellation(@RequestParam("uid") String uid){
        return tnqQueryService.loanSummaryForCancellation(uid);
    }

    /**
     * 创建凭证同步任务
     *
     * @param req 凭证同步任务创建请求
     * @return CertificateSyncTaskResp
     */
    @ApiOperation(value = "创建凭证同步任务")
    @PostMapping(value = "/certificate/sync", produces = "application/json;charset=UTF-8")
    public CertificateSyncResp createCertificateSyncTask(@Valid @RequestBody CertificateSyncTaskCreateReq req) {
        return certificateService.createSyncTask(req);
    }

    /**
     * 查询凭证记录
     *
     * @param req 凭证记录查询请求
     * @return List<CertificateQueryResp>
     */
    @ApiOperation(value = "查询凭证记录")
    @PostMapping(value = "/certificate/query", produces = "application/json;charset=UTF-8")
    public CertificateQueryResp certificateQuery(@Valid @RequestBody CertificateRecordQueryReq req) {
        return certificateService.certificateQuery(req);
    }

    /**
     * 账务同步
     *
     * @param loanSyncReq 账务同步请求
     * @return LoanSyncResp
     */
    @ApiOperation(value = "账务同步")
    @PostMapping(value = "/loan/sync", produces = "application/json;charset=UTF-8")
    public LoanSyncResp syncLoan(@Valid @RequestBody LoanSyncReq loanSyncReq){
        return loanSyncService.syncLoan(loanSyncReq);
    }

}
