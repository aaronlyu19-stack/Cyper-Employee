package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateCommonService;
import cn.caijiajia.loan.common.req.order.CancelOrderReq;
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
public class LoanCancelOrderProcess extends RecreatePipelineProcess {

    @Autowired
    private LoanTryHoldOnProcess loanTryHoldOnProcess;

    @Autowired
    private RecreateCommonService recreateCommonService;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder loanCancelOrderProcess start");
        RecreateOrderSnapshotExtBo snapshotExtBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        CancelOrderReq cancelOrderReq = CancelOrderReq.builder()
                .isLoanPay(false)
                .creationSerial(snapshotExtBo.getCreationSerial())
                .couponId(snapshotExtBo.getCoupon() == null? null : snapshotExtBo.getCoupon().getCouponId())
                .build();
        TransResultStatus cancelStatus =  integrationService.loanRebuildConcel(cancelOrderReq);
        if(TransResultStatus.UNKNOWN.equals(cancelStatus)){
            pauseCurrent(processParameter);
        }
        return nextProcess(loanTryHoldOnProcess, snapshot.getOrderSnapshotNo());
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.info("recreateOrder loanCancelOrderProcess异常:", ex);
        return pauseCurrent(processParameter);
    }


}