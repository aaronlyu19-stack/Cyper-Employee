package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateMapperProxy;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.reconciliation.common.bo.AuditOrExeStatus;
import cn.caijiajia.reconciliation.common.constants.GlobalConstants;
import cn.caijiajia.reconciliation.common.req.repair.SubProcessResultReq;
import cn.caijiajia.reconciliation.feignclient.ReconciliationFeignClient;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NoticeReconciliationProcess extends AbstractPipelineProcess {

    @Autowired
    private ReconciliationFeignClient reconciliationFeignClient;

    @Autowired
    protected RecreateMapperProxy mapperProxy;

    public static Set<String> STATUS_LIST = Sets.newHashSet(WorkOrderStatusEnum.FINISHED.name(),
            WorkOrderStatusEnum.REJECTED.name(), WorkOrderStatusEnum.EXPIRED.name());

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        String workOrderNo = processParameter.getPipelineTask().getSerial();
        log.info("noticeReconciliationProcess workOrderNo:{}", workOrderNo);
        RecreateTicket ticket = mapperProxy.findByRecreateNo(workOrderNo);
        String status = ticket.getStatus();
        if (STATUS_LIST.contains(status)) {
            return doProcess(ticket, status);
        }
        return paused();
    }

    private ProcessResult doProcess(RecreateTicket ticket, String status) {
        try {
            if (GlobalConstants.RECONCILIATION.equals(ticket.getSubmitBy())) {
                SubProcessResultReq processResultReq = new SubProcessResultReq();
                processResultReq.setBizWorkOrderNo(ticket.getAuditNo());
                processResultReq.setStepBizSerial(ticket.getRecreateNo());
                if (WorkOrderStatusEnum.FINISHED.name().equals(status)) {
                    List<RecreateOrderSnapshot> orderSnapshots = mapperProxy.getRecreateOrderSnapshot(ticket.getRecreateNo());
                    Map<String, String> collect = orderSnapshots.stream().collect(Collectors
                            .toMap(RecreateOrderSnapshot::getDockingOrderNo, RecreateOrderSnapshot::getLoanNewOrderNo));
                    HashMap<String, Object> extend = new HashMap<>();
                    extend.put("repairInfo", collect);
                    processResultReq.setExtendMap(extend);
                    processResultReq.setStatus(AuditOrExeStatus.SUCCESS);
                    processResultReq.setExecuted(Boolean.TRUE);
                } else {
                    processResultReq.setStatus(AuditOrExeStatus.FAILURE);
                    processResultReq.setExecuted(Boolean.FALSE);
                }
                reconciliationFeignClient.callBackReconSubProcessResult(processResultReq);
            }
            return terminalProcess();
        } catch (Exception ex) {
            log.info("recreateOrder noticeReconciliationProcess异常:", ex);
            return paused();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}