package cn.caijiajia.accountingoperation.service.basetask;

import cn.caijiajia.accountingoperation.common.constants.RebuildAuditStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.AccountingAdjustMsg;
import cn.caijiajia.accountingoperation.common.msg.RebuildFailOrderMsg;
import cn.caijiajia.accountingoperation.domain.WorkOrderRebuildFailOrder;
import cn.caijiajia.accountingoperation.domain.WorkOrderRebuildFailOrderExample;
import cn.caijiajia.accountingoperation.mapper.WorkOrderRebuildFailOrderMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@JobInfo
public class RebuildFailOrderTask extends JobExecutor {

    @Autowired
    private WorkOrderRebuildFailOrderMapper workOrderRebuildFailOrderMapper;

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;


    @Override
    public JobResult execute(String workOrderNo) {
        WorkOrderRebuildFailOrderExample example = new WorkOrderRebuildFailOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<WorkOrderRebuildFailOrder> failOrderList = workOrderRebuildFailOrderMapper.selectByExample(example);
        for (WorkOrderRebuildFailOrder failOrder : failOrderList) {
            if (RebuildAuditStatusEnum.ACCOUNTING_AUDITED.toString().equals(failOrder.getAuditStatus())) {
                accountingOperationProducer.sendAdjustMsg(AccountingAdjustMsg
                        .builder()
                        .adjustEvent(AccountingAdjustMsg.AccountingAdjustEventEnum.REBUILD_FAIL_ORDER_EVENT)
                        .adjustMsg(RebuildFailOrderMsg.builder().stageOrderNo(failOrder.getStageOrderNo()).firstInterestDate(failOrder.getLendDate()).build())
                        .idempotentKey(UUID.randomUUID().toString())
                        .build());
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
