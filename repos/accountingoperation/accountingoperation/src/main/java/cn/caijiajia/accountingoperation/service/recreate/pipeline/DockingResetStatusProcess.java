package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateRemoteBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateCommonService;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author yuyizhao
 */
@Slf4j
@Service
public class DockingResetStatusProcess extends RecreatePipelineProcess {
    @Autowired
    private DockingWaitResetSuccessProcess waitResetSuccessProcess;

    @Autowired
    private RecreateCommonService recreateCommonService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder dockingResetStatusProcess start");
        boolean isOpenBank = CollectionUtils.isNotEmpty(configs.getRecreateConfigBo().getOpenBanks()) && !configs.getRecreateConfigBo().getOpenBanks().contains(snapshot.getDockingBank());
        if (isOpenBank) {
            return ProcessResult.builder()
                    .nextProcess(waitResetSuccessProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .resultParam(processParameter.getRequestParam())
                    .build();
        }

        RecreateRemoteBo remoteBo = integrationService.dockingResetStatus(UUID.randomUUID().toString(),
                snapshot.getDockingBank(), snapshot.getDockingOrderNo(),snapshot.getLoanNewOrderNo(), snapshot.getUid(),recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData()).getLoanOrderCreatedAt());
        if (remoteBo.isSuccess()) {
            return ProcessResult.builder()
                    .nextProcess(waitResetSuccessProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .resultParam(processParameter.getRequestParam())
                    .build();
        } else {
            return pauseCurrent(processParameter);
        }
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.warn("recreateOrder dockingResetStatusProcess异常：", ex);
        return pauseCurrent(processParameter);
    }


}

