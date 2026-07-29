package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateIntegrationService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateMapperProxy;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author yuyizhao
 */
@Slf4j
public abstract class RecreatePipelineProcess extends AbstractPipelineProcess {
    @Autowired
    protected RecreateMapperProxy mapperProxy;
    @Autowired
    @Setter
    protected RecreateIntegrationService integrationService;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        String workOrderNo = processParameter.getPipelineTask().getSerial();
        RecreateOrderSnapshot snapshot = mapperProxy.findBySnapshotNo(workOrderNo);
        RecreateTicket ticket = mapperProxy.findByRecreateNo(snapshot.getRecreateNo());
        try {
            log.info("Recreate order start process {}", workOrderNo);
            return doProcess(processParameter, ticket, snapshot);
        } catch (Exception ex) {
            log.warn("Recreate order process error {}", workOrderNo, ex);
            return handleException(processParameter, ticket, snapshot, ex);
        }

    }

    protected abstract ProcessResult doProcess(ProcessParameter processParameter,
                                               RecreateTicket recreateTicket,
                                               RecreateOrderSnapshot snapshot);

    protected abstract ProcessResult handleException(ProcessParameter processParameter,
                                                     RecreateTicket recreateTicket,
                                                     RecreateOrderSnapshot snapshot,
                                                     Exception ex);

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    protected ProcessResult pauseCurrent(ProcessParameter processParameter) {
        return ProcessResult.builder()
                .nextProcess(this)
                .processExecStatus(PipelineExecStatus.PAUSED)
                .resultParam(processParameter.getRequestParam())
                .build();
    }
}
