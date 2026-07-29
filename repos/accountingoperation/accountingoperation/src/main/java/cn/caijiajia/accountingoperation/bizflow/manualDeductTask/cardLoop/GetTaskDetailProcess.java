package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description: 扣款任务试算
 * @Date:Create: in 2024/4/7 14:58
 */
@Service("getTaskDetailProcess")
@Slf4j
public class GetTaskDetailProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始执行任务试算", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        if (ManualDeductRequestTypeEnum.MANUAL_DEDUCT == manualDeductTaskContext.getRequestType()) {
            manualDeductTaskService.manualDeductTaskDetailTrial(manualDeductTaskContext);

        } else if (ManualDeductRequestTypeEnum.BATCH_MANUAL_DEDUCT == manualDeductTaskContext.getRequestType()) {
            manualDeductTaskService.batchManualDeductTaskDetailTrial(manualDeductTaskContext);
        }
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.getTaskDetailProcess;
    }

    @Override
    protected void handExceptionBizStatus(ManualDeductTaskContext context, Exception exception) {
        log.error("getTaskDetailProcess error", exception);
        manualDeductTaskService.updateManualDeductTaskFail(context.getRequestSerial(), context.getDeductNo(), exception);
    }
}
