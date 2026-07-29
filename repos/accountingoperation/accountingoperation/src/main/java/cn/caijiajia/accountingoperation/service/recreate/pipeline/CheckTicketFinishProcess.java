package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author yuyizhao
 */
@Slf4j
@Service
public class CheckTicketFinishProcess extends RecreatePipelineProcess {

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder checkTicketFinishProcess start");
        boolean result = mapperProxy.checkTicketFinish(recreateTicket);
        if (result) {
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.DONE)
                    .resultParam(processParameter.getRequestParam())
                    .build();
        }
        return pauseCurrent(processParameter);
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.info("recreateOrder checkTicketFinishProcess异常:", ex);
        return pauseCurrent(processParameter);
    }

    @Override
    public boolean isTerminal() {
        return true;
    }
}