package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.constant.ApplicationFeignName;
import cn.caijiajia.loancore.common.req.CertificateRecordQueryReq;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import cn.caijiajia.loancore.common.req.TnqLoanQueryReq;
import cn.caijiajia.loancore.common.resp.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 借据
 *
 * @author wangtaotao
 */
@FeignClient(
        value = ApplicationFeignName.APPLICATION_FEIGN_NAME,
        path = "/" + ApplicationFeignName.APPLICATION_FEIGN_NAME
)
public interface LoanClient {

    /**
     * 放款成功借据查询
     *
     * @param req req
     * @return TnqLoanQueryResp
     */
    @RequestMapping(value = "/tnq/lentLoanQuery", method = RequestMethod.POST)
    TnqLoanQueryResp lentLoanQuery(@RequestBody TnqLoanQueryReq req);

    /**
     * 用户注销流程贷款摘要查询
     *
     * @param uid uid
     * @return UserCancellationCheckResp
     */
    @GetMapping("/tnq/loanSummaryForCancellation")
    UserCancellationCheckResp loanSummaryForCancellation(@RequestParam("uid") String uid);

    /**
     * 创建凭证同步任务
     *
     * @param req 凭证同步任务创建请求
     * @return CertificateSyncTaskResp
     */
    @PostMapping(value = "/certificate/sync", produces = "application/json;charset=UTF-8")
    CertificateSyncResp createCertificateSyncTask(@Valid @RequestBody CertificateSyncTaskCreateReq req);

    /**
     * 查询凭证记录
     *
     * @param req 凭证记录查询请求
     * @return List<CertificateQueryResp>
     */
    @PostMapping(value = "/certificate/query", produces = "application/json;charset=UTF-8")
    CertificateQueryResp certificateQuery(@Valid @RequestBody CertificateRecordQueryReq req);

    /**
     * 账务同步
     *
     * @param loanSyncReq 账务同步请求
     */
    @PostMapping(value = "/loan/sync", produces = "application/json;charset=UTF-8")
    LoanSyncResp syncLoan(@Valid @RequestBody LoanSyncReq loanSyncReq);

}
