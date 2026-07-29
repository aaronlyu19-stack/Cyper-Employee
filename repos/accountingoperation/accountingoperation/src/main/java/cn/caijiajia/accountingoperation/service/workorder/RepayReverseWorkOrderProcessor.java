package cn.caijiajia.accountingoperation.service.workorder;

import cn.caijiajia.accountingoperation.common.constants.RepayReverseAuditStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.AccountingAdjustMsg;
import cn.caijiajia.accountingoperation.common.msg.RepayReverseMsg;
import cn.caijiajia.accountingoperation.common.req.WorkOrderForm;
import cn.caijiajia.accountingoperation.common.resp.GetRepayReverseWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderRepayReverse;
import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseExample;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.mapper.WorkOrderRepayReverseMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Name: RepayReverseWorkOrderProcessor<br>
 * Date: 2018/5/18<br>
 * Time: 下午5:17<br>
 *
 * @author yaocheng
 */
@Component
public class RepayReverseWorkOrderProcessor implements WorkOrderProcessor {

    @Autowired
    private RepayReverseService repayReverseService;
    private static final String SYSTEM = StringUtils.EMPTY;
    @Autowired
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Autowired
    private WorkOrderRepayReverseMapper workOrderRepayReverseMapper;

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Override
    public void rejectWorkOrder(WorkOrderForm form) {
        final List<WorkOrderRepayReverseWithBLOBs> workOrders = getWorkOrder(form);
        final Date auditDate = new Date();
        for (WorkOrderRepayReverseWithBLOBs workOrder : workOrders) {
            validateRejectWorkOrder(workOrder, form);
            form.setRepayReverseAuditStatusEnum(RepayReverseAuditStatusEnum.REJECTED);
            copyWorkOrderInfoFromForm(form, workOrder, auditDate);
        }
        // 1. 与 flowplus 交互
        flowplusFeignDelegator.completeTask(form.getTaskId(), createMessage(false));
        // 2 交互成功之后更新数据
        updateAllWorkOrders(workOrders);
    }

    private static Map<String, Object> createMessage(boolean isApprove) {
        return ImmutableMap.of("message", isApprove ? "yes" : "no");
    }

    public void updateAllWorkOrders(Iterable<WorkOrderRepayReverseWithBLOBs> workOrders) {
        for (WorkOrderRepayReverseWithBLOBs workOrder : workOrders) {
            workOrderRepayReverseMapper.updateByPrimaryKeySelective(workOrder);
        }
    }

    public static void copyWorkOrderInfoFromForm(WorkOrderForm form, WorkOrderRepayReverseWithBLOBs workOrder, Date auditDate) {
        workOrder.setStatus(form.getRepayReverseAuditStatusEnum().toString());
        workOrder.setAuditor(form.getAuditor());
        workOrder.setAuditDate(auditDate);
        workOrder.setRejectReason(form.getRejectReason());
    }

    private static void validateRejectWorkOrder(WorkOrderRepayReverseWithBLOBs workOrder, WorkOrderForm form) {
        if (SYSTEM.equals(workOrder.getOperator())) {
            throw new CjjClientException(ErrorResponseConstants.SYSTEM_ORDER_CANNOT_REJECT_CODE, ErrorResponseConstants.SYSTEM_ORDER_CANNOT_REJECT_MESSAGE);
        }
        validateLegalUpdateOrder(workOrder, form);
    }

    public static void validateLegalUpdateOrder(WorkOrderRepayReverseWithBLOBs workOrder, WorkOrderForm form) {
        final RepayReverseAuditStatusEnum statusEnum = RepayReverseAuditStatusEnum.safeValueOf(workOrder.getStatus());
        assertFalse(RepayReverseAuditStatusEnum.FINISHED_STATUS.contains(statusEnum));
        if (workOrder.getOperator().equals(SYSTEM) && statusEnum == RepayReverseAuditStatusEnum.INIT) {
            // 系统发单 第一次状态的 check 需要额外处理
            assertFalse(form.getRepayReverseAuditStatusEnum() != RepayReverseAuditStatusEnum.ACCOUNTING_RE_CHECK);
            return;
        }
        assertFalse(notUpdateStatusLegal(form, statusEnum));
    }

    private static void assertFalse(boolean condition) {
        if (condition) {
            throw new CjjClientException(ErrorResponseConstants.UPDATE_STATUS_ILLEGAL_CODE, ErrorResponseConstants.UPDATE_STATUS_ILLEGAL_MESSAGE);
        }
    }

    private static boolean notUpdateStatusLegal(WorkOrderForm form, RepayReverseAuditStatusEnum statusEnum) {
        final RepayReverseAuditStatusEnum repayReverseAuditStatusEnum = form.getRepayReverseAuditStatusEnum();
        return repayReverseAuditStatusEnum != null &&
                repayReverseAuditStatusEnum != RepayReverseAuditStatusEnum.REJECTED &&
                // 这个序数必然是我们想要的顺序 当前的在下一个后面一位(当不上拒绝的时候
                repayReverseAuditStatusEnum.ordinal() != statusEnum.ordinal() + 1;
    }

    private List<WorkOrderRepayReverseWithBLOBs> getWorkOrder(WorkOrderForm form) {
        return getWorkOrderRepayReverseWithBLOBs(form.getWorkOrderNo());
    }

    private List<WorkOrderRepayReverseWithBLOBs> getWorkOrderRepayReverseWithBLOBs(String workOrderNo) {
        final WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        final List<WorkOrderRepayReverseWithBLOBs> list = workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(list)) {
            throw new CjjClientException(ErrorResponseConstants.ORDER_NOT_EXIST_CODE, ErrorResponseConstants.ORDER_NOT_EXIST_MESSAGE);
        }
        return list;
    }

    @Override
    @Transactional(transactionManager = "transactionManager0")
    public void approveWorkOrder(WorkOrderForm form) {
        final List<WorkOrderRepayReverseWithBLOBs> workOrders = getWorkOrder(form);
        Date auditDate = new Date();
        for (WorkOrderRepayReverseWithBLOBs workOrder : workOrders) {
            validateLegalUpdateOrder(workOrder, form);
            copyWorkOrderInfoFromForm(form, workOrder, auditDate);
        }
        updateAllWorkOrders(workOrders);
        flowplusFeignDelegator.completeTask(form.getTaskId(), createMessage(true));
    }

    public void sendMsgWith(String workOrderNo) {
        GetRepayReverseWorkOrderResp repayReverseWorkOrder = repayReverseService.getRepayReverseWorkOrder(workOrderNo);
        for (WorkOrderRepayReverse reverse : repayReverseWorkOrder.getList()) {
            Long accountTradeId = reverse.getAccountTradeId();
            if (repayReverseService.countByAccountTradeIdAndStatus(accountTradeId,
                    RepayReverseAuditStatusEnum.ACCOUNTING_RE_CHECK) != 1) {
                throw new CjjClientException(ErrorResponseConstants.UPDATE_STATUS_ILLEGAL_CODE, "当前tc数量不对,id:" + accountTradeId);
            }
            if (repayReverseService.countByAccountTradeIdAndStatus(accountTradeId,
                    RepayReverseAuditStatusEnum.ADJUST_SUCCESS) != 0
                    && repayReverseService.countByAccountTradeIdAndStatus(accountTradeId,
                    RepayReverseAuditStatusEnum.ACCOUNTING_AUDITED) != 0) {
                throw new CjjClientException(ErrorResponseConstants.UPDATE_STATUS_ILLEGAL_CODE, "当前tc存在成功反冲,id:" + accountTradeId);
            }

        }
        accountingOperationProducer.sendAdjustMsg(AccountingAdjustMsg
                .builder()
                .adjustEvent(AccountingAdjustMsg.AccountingAdjustEventEnum.REPAY_REVERSE_EVENT)
                .adjustMsg(new RepayReverseMsg(workOrderNo,
                        repayReverseWorkOrder))
                .idempotentKey(UUID.randomUUID().toString())
                .build());
    }
}
