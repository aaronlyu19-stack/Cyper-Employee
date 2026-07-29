package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateRemoteBo;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateCommonService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author yuyizhao
 */
@Slf4j
@Service
public class CheckAccountBalanceProcess extends RecreatePipelineProcess {

    @Autowired
    private LoanTryOrderProcess loanTryOrderProcess;

    @Autowired
    private CheckAccountBalanceHoldOnProcess checkAccountBalanceHoldOnProcess;
    @Autowired
    private RecreateCommonService recreateCommonService;


    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder checkAccountBalanceProcess start:recreateNo:{}", recreateTicket.getRecreateNo());
        GetLimitResp limitResp = integrationService.listLimits(snapshot.getUid(),
                snapshot.getBusinessType());
        if (limitResp.getRiskAvailableAcl() < snapshot.getDockingTotalPrinciple()) {
            int limit = limitResp.getRiskCreditAcl() + (snapshot.getDockingTotalPrinciple() - limitResp.getRiskAvailableAcl());
            RecreateOrderSnapshotExtBo extBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
            RecreateRemoteBo remoteBo = integrationService.adjustLimit(bizSerial(snapshot),
                    snapshot.getUid(), snapshot.getBusinessType(), limit, extBo.getChannel());
            Checker.checkArgument(remoteBo != null && remoteBo.isSuccess(), remoteBo.getMessage());
        }
        return ProcessResult.builder()
                .nextProcess(loanTryOrderProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(processParameter.getRequestParam())
                .build();
    }

    private String bizSerial(RecreateOrderSnapshot snapshot) {
        return snapshot.getOrderSnapshotNo();
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.warn("recreateOrder checkAccountBalanceProcess异常:", ex);
        return nextProcess(checkAccountBalanceHoldOnProcess, snapshot.getOrderSnapshotNo());
    }


}
