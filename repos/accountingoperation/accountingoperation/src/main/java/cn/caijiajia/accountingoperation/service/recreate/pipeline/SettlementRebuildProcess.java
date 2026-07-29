package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateRemoteBo;
import cn.caijiajia.accountingoperation.common.constants.RecreateOrderSnapshotStatus;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateIntegrationService;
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
public class SettlementRebuildProcess extends RecreatePipelineProcess {
    @Autowired
    private CheckTicketFinishProcess ticketFinishProcess;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder settlementRebuildProcess start");
        RecreateRemoteBo remoteBo = integrationService.settlementRebuild(snapshot.getBank(),
                snapshot.getLoanOrderNo(), snapshot.getLoanNewOrderNo());
        Checker.checkArgument(remoteBo != null && remoteBo.isSuccess(), remoteBo.getMessage());
        mapperProxy.saveSnapshotStatus(snapshot, RecreateOrderSnapshotStatus.SUCCESS);
        return ProcessResult.builder()
                .nextProcess(ticketFinishProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(processParameter.getRequestParam())
                .build();
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.info("recreateOrder settlementRebuildProcess异常:", ex);
        return pauseCurrent(processParameter);
    }

}