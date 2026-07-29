package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.bo.cert.*;
import cn.caijiajia.bankgateway.common.req.ApplyFundCertReq;
import cn.caijiajia.bankgateway.common.req.PullCertFileReq;
import cn.caijiajia.fundcore.bo.cert.TransferCertReq;
import cn.caijiajia.fundcore.service.certdeal.CertIssueService;
import cn.caijiajia.fundcore.service.certdeal.pull.CertPullService;
import cn.caijiajia.fundcore.service.standcert.FundStandCertService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.controller
 * @BelongsProject: fundcore
 * @Description：证明申请相关处理
 * @date 4/20/23 1:53 PM
 * @Version 1.0
 */

@RestController
@RequestMapping("/cert")
@Api(description = "证明申请相关处理")
public class CertIssueController {

    @Autowired
    private CertIssueService certIssueService;
    @Autowired
    private CertPullService certPullService;
    @Autowired
    private FundStandCertService fundStandCertService;

    @PostMapping(value = "/issue/details")
    @ApiOperation("证明开具明细查询接口")
    public IssueDetailsResp certIssueDetails(@RequestBody @Valid IssueDetailsReq issueDetailsReq) {
        return certIssueService.certIssueDetails(issueDetailsReq);
    }


    @PostMapping(value = "/issue/info/init")
    @ApiOperation("证明开具信息初始化")
    public void initCertIssueInfo(@RequestBody IssueInfoInsertReq issueInfoInsertReq) {
        certIssueService.initCertIssueInfo(issueInfoInsertReq);
    }

    @GetMapping(value = "/issue/batch/info")
    @ApiOperation("文件批次明细查询")
    public List<IssueDetailsResp.CertIssueInfo> certBatchDetails(@RequestParam("bankCode") String bankCode, @RequestParam("batchNo") String batchNo) {
        return certIssueService.certIssueDetails(bankCode, batchNo);
    }

    @PostMapping(value = "/issue/deal")
    @ApiOperation("文件开具处理")
    public CertDealResp certDeal(@RequestBody CertDealReq certDealReq) {
        return certIssueService.certDeal(certDealReq);
    }

    @PostMapping(value = "/issue/delete")
    @ApiOperation("文件批批次删除")
    public void batchDeleteCert(@RequestBody CertDealReq certDealReq) {
        certIssueService.batchDeleteCert(certDealReq);
    }

    @GetMapping(value = "/issue/retry")
    @ApiOperation("证明重推")
    public void retryIssue(@RequestParam("batchNo") String batchNo, @RequestParam("bankCode") String bankCode) {
        certIssueService.retryIssue(batchNo, bankCode);
    }

    @PostMapping(value = "/issue/retry")
    @ApiOperation("证明重推-by订单")
    public void retryIssueByOrders(@RequestBody CertRetryOdersReq certRetryOdersReq) {
        certIssueService.retryIssueByOrders(certRetryOdersReq);
    }

    @PostMapping(value = "/upload")
    @ApiOperation("证明上送")
    public void certUpload(@RequestBody CertUploadReq certUploadReq) {
        certIssueService.certUpload(certUploadReq);
    }

    @PostMapping(value = "/query")
    @ApiOperation("凭证获取")
    public CertQueryResp certQuery(@RequestBody CertQueryReq certQueryReq) {
        return certIssueService.certQuery(certQueryReq);
    }

    @PostMapping(value = "/transferCertByBizDate")
    @ApiOperation("根据日期转移凭证文件")
    public void transferCertByBizDate(@RequestBody TransferCertReq transferFileReq) {
        certPullService.transferCertByBizDate(transferFileReq);
    }

    @PostMapping(value = "/handFile2Cert")
    @ApiOperation("根据日期转移凭证文件")
    public void handFile2Cert(@RequestBody TransferCertReq transferFileReq) {
        certPullService.handFile2Cert(transferFileReq);
    }

    /**
     * 用于凭证日常的拉取任务
     * @param pullCertFileReq
     */
    @PostMapping(value = "/pullCertFile")
    @ApiOperation("执行凭证拉取")
    public void pullCertFile(@RequestBody PullCertFileReq pullCertFileReq) {
        fundStandCertService.pullCertFile(pullCertFileReq);
    }

    @PostMapping(value = "/applyFundCert")
    @ApiOperation("申请资方凭证")
    public void applyFundCert(@RequestBody ApplyFundCertReq applyFundCertReq) {
        fundStandCertService.applyCert(applyFundCertReq);
    }

}
