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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author yuyizhao
 */
@Slf4j
@Service
public class LeRebuildProcess extends RecreatePipelineProcess {
    @Autowired
    private SettlementRebuildProcess settlementRebuildProcess;

    @Autowired
    private RecreateCommonService recreateCommonService;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder leRebuildProcess start");
        RecreateOrderSnapshotExtBo snapshotExtBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        RecreateRemoteBo remoteBo = integrationService.leRebuild(snapshot.getUid(),
                snapshot.getLoanOrderNo(), snapshot.getLoanNewOrderNo(),snapshotExtBo.getCusOrderNo());
        Checker.checkArgument(remoteBo != null && remoteBo.isSuccess(), remoteBo.getMessage());
        return ProcessResult.builder()
                .nextProcess(settlementRebuildProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(processParameter.getRequestParam())
                .build();
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.warn("recreateOrder leRebuildProcess异常:", ex);
        return pauseCurrent(processParameter);
    }


}
