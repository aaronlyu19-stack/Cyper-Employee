package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateCommonService;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ConfirmDeductAvailableLimitProcess extends RecreatePipelineProcess {


    @Autowired
    private RecreateCommonService recreateCommonService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private LeRebuildProcess leRebuildProcess;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder ConfirmDeductAvailableLimitProcess start:recreateNo:{}", recreateTicket.getRecreateNo());
        RecreateOrderSnapshotExtBo extBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        //confirm额度扣减
        creditAccountFeignClient.confirmDeductAvailableLimit(extBo.getCreationSerial());
        return nextProcess(leRebuildProcess);
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot, Exception ex) {
        log.warn("recreateOrder ConfirmDeductAvailableLimitProcess异常:", ex);
        return pauseCurrent(processParameter);
    }
}