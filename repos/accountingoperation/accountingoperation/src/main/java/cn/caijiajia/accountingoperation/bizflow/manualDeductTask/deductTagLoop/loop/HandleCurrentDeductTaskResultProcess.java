package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.deductTagLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.constants.SparklingFact;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description: 判断是否继续执行下一个扣款任务
 * @Date:Create: in 2024/4/7 14:58
 */
@Service("handleCurrentDeductTaskResultProcess")
@Slf4j
public class HandleCurrentDeductTaskResultProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;
    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;
    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始执行处理扣款结果", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        boolean continueDeductTask = manualDeductTaskService.isContinueDeductTask(manualDeductTaskContext);
        if (!continueDeductTask) {
            processContext.addFact(SparklingFact.TASK_LOOP_END, Indicator.Y.name());
        }

        return createSuccessProcessResult();
    }



    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.handleCurrentDeductTaskResultProcess;
    }
}
