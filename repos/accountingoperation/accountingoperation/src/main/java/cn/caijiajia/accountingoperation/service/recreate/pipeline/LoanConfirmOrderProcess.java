package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateIntegrationService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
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
public class LoanConfirmOrderProcess extends RecreatePipelineProcess {
    @Autowired
    private RecreateIntegrationService integrationService;

    @Autowired
    private ConfirmDeductAvailableLimitProcess confirmDeductAvailableLimitProcess;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder loanConfirmOrderProcess start");
        TransResultStatus transResultStatus = integrationService.loanConfirmNew(snapshot);
        if (TransResultStatus.SUCCESS.equals(transResultStatus)) {
            return nextProcess(confirmDeductAvailableLimitProcess,processParameter.getRequestParam());
        }
        return pauseCurrent(processParameter);
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.warn("recreateOrder loanConfirmOrderProcess异常:", ex);
        return pauseCurrent(processParameter);
    }

}
