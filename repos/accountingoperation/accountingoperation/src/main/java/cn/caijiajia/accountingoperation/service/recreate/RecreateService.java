package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.PipelineTaskEnum;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.domain.RecreateUploadRecord;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.recreate.pipeline.NoticeReconciliationProcess;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import cn.caijiajia.reconciliation.common.constants.GlobalConstants;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class RecreateService {
    @Autowired
    private RecreateValidateService recreateValidateService;
    @Autowired
    private RecreateMapperProxy mapperProxy;
    @Autowired
    private FlowplusRpcService flowplusRpcService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;

    @Autowired
    private NoticeReconciliationProcess reconciliationProcess;

    @Autowired
    private Configs configs;

    public RecreateTicket submit(RecreateSubmitReq submitReq) {
        List<RecreateUploadRecord> records = mapperProxy.queryRecords(submitReq.getBatchNo());
        records = recreateValidateService.validateSubmit(submitReq, records);
        RecreateTicket ticket = mapperProxy.saveTicket(records, submitReq);
        try {
            List<RecreateOrderSnapshot> snapshot = mapperProxy.getRecreateOrderSnapshot(ticket.getRecreateNo());
            ProcessInstanceResp resp = flowplusRpcService.startRecreateWorkOrder(submitReq, ticket, snapshot);
            Checker.checkArgument(StringUtils.isNotBlank(resp.getOrderNo()), "BPM发单失败");
            mapperProxy.updateAudit(ticket, resp.getOrderNo());
            ticket.setAuditNo(resp.getOrderNo());
        } catch (Exception ex) {
            mapperProxy.updateFailRecord(ticket, submitReq.getSubmitBy(), "BPM发单失败", WorkOrderStatusEnum.EXCEPTION);
            log.warn("Recreate ticket bpm error {}", ticket.getRecreateNo(), ex);
        }
        return ticket;
    }

    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message) {
        String workOrderNo = message.getOrderNo();
        distributedLock.lock(Constants.RECREATE_LOCK_PRE + workOrderNo);
        RecreateTicket ticket = mapperProxy.getByWorkOrderNo(workOrderNo);
        if (Objects.isNull(ticket)) {
            log.warn("Recreate order【{}】不存在，请核对", workOrderNo);
            return;
        }
        if (!Constants.NOT_FINISHED_WORK_ORDER_STATUS.contains(ticket.getStatus())) {
            log.warn("Recreate order【{}】已经被处理，请核对", workOrderNo);
            return;
        }
        try {
            WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(message.getStatus());
            switch (workOrderStatusEnum) {
                case APPROVING:
                    log.info("Recreate order[{}]审核中，审核人[{}]", workOrderNo, message.getOperator());
                    break;
                case EXPIRED:
                    mapperProxy.updateFailRecord(ticket, message.getOperator(), "过期工单", workOrderStatusEnum);
                    log.info("Recreate order[{}]审核已过期", workOrderNo);
                    noticeReconciliation(ticket);
                    break;
                case REJECTED:
                    mapperProxy.updateFailRecord(ticket, message.getOperator(), message.getReason(), workOrderStatusEnum);
                    log.info("Recreate order[{}]被踢退，审核人[{}]，踢退原因[{}]", workOrderNo, message.getOperator(), message.getRejectReason());
                    noticeReconciliation(ticket);
                    break;
                case SUCCESS:
                    successDeal(message.getOperator(),message.getReason(), ticket, workOrderStatusEnum);
                    break;
                default:
                    log.error("Recreate order[{}]状态非法", workOrderNo);
                    break;
            }
        } catch (Exception ex) {
            log.warn("Handle recreate message error", ex);
        } finally {
            distributedLock.unlock(Constants.RECREATE_LOCK_PRE + workOrderNo);
        }
    }

    public void successDeal(String operator,String reason, RecreateTicket ticket, WorkOrderStatusEnum workOrderStatusEnum) {
        log.info("审批通过,下面执行重建工单! recreateNo:{}", ticket.getRecreateNo());
        // 执行补建流程
        mapperProxy.updateApproveRecord(ticket, operator, reason, workOrderStatusEnum);
        // 通知神灯最终结果
        noticeReconciliation(ticket);
    }

    public void noticeReconciliation(RecreateTicket ticket) {
        if (GlobalConstants.RECONCILIATION.equals(ticket.getSubmitBy())) { //只有神灯来的重建工单需要通知
            String recreateNo = ticket.getRecreateNo();
            pipelineTaskFactory.newPipelineTask(recreateNo, PipelineTaskEnum.RECREATE_WORK_ORDER.toString(),
                    reconciliationProcess, recreateNo);
        }
    }
}