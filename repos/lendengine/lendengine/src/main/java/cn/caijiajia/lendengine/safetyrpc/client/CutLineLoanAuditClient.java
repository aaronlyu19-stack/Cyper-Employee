package cn.caijiajia.lendengine.safetyrpc.client;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.riskbizcore.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.riskbizcore.common.req.LoanAuditReq;
import cn.caijiajia.riskbizcore.common.resp.LoanAuditResp;
import cn.caijiajia.riskbizcore.feignclient.LoanAuditFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 断直连风控审核相关操作处理类
 *
 * @author 付晓飞
 * @date 2022/11/22 2:34 下午
 */
@Service
public class CutLineLoanAuditClient {

    private static final int LOAN_AUDIT_SUBMIT_FUSE_TIMEOUT_TIME = 5000;

    @Autowired
    private LoanAuditFeignClient loanAuditFeignClient;

    public static LoanAuditResp buildDefaultLoanAuditResult() {
        LoanAuditResp loanAuditResp = new LoanAuditResp();
        loanAuditResp.setAuditStatus(LoanAuditStatusEnum.AUDIT);
        return loanAuditResp;
    }

    /**
     * 风控内审审核提交
     *
     * @param loanAuditReq 审核提交请求
     * @param fuse         是否熔断
     * @return 审核结果
     */
    public LeLoanAuditResp loanAuditInnerSubmit(LoanAuditReq loanAuditReq,
                                                boolean fuse) {
        // 异步调用做熔断
        HttpFuseResp<LoanAuditResp> loanAuditRespHttpFuseResp = HttpFuseUtils.doPostWithFuse(() -> loanAuditFeignClient.loanAudit(loanAuditReq),
                HttpFuseConfig.of(LOAN_AUDIT_SUBMIT_FUSE_TIMEOUT_TIME, fuse),
                CutLineLoanAuditClient::buildDefaultLoanAuditResult);
        LoanAuditResp loanAuditResult = loanAuditRespHttpFuseResp.getData();
        return LeLoanAuditResp.of(loanAuditResult.getAuditStatus().name(), loanAuditResult.getReason(), null);
    }

    /**
     * 风控内审结果查询
     *
     * @param lendApplyBo 订单信息
     * @param uid         uid
     * @return 审核结果
     */
    public LeLoanAuditResp loanAuditInnerResult(LendApplyBo lendApplyBo, String uid) {
        LoanAuditResp loanAuditResp = loanAuditFeignClient.loanResult(lendApplyBo.getStageOrderNo(), uid);
        return LeLoanAuditResp.of(loanAuditResp.getAuditStatus().name(), loanAuditResp.getReason(), loanAuditResp.getOuts());
    }
}
