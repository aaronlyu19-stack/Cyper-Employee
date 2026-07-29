package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.deductTagLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bo.manualdeduct.DeductDetailBo;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description: 设置当前扣款阶段
 * @Date:Create: in 2024/4/7 14:58
 */
@Service("updateDeductTagProcess")
@Slf4j
public class UpdateDeductTagProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;
    @Autowired
    private ManualDeductTaskService manualDeductTaskService;
    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始执行设置当前扣款阶段", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        // 获取当前扣款阶段
        DeductTagEnum currentDeductTag = manualDeductTaskService.getNextDeductTagEnum(manualDeductTaskContext.getCurrentDeductTag(), manualDeductTaskContext.getSplitDeductDetails());
        Checker.checkAndThrowException(currentDeductTag == null, Constants.MANUAL_DEDUCT_TASK_SUBMIT_FAIL_NO_DEDUCT_DETAIL);
        manualDeductTaskContext.setCurrentDeductTag(currentDeductTag);
        // 设置当前扣款明细
        DeductDetailBo currentDeductDetailBo = manualDeductTaskService.getDeductDetailBo(currentDeductTag, manualDeductTaskContext.getSplitDeductDetails());
        manualDeductTaskContext.setCurrentDeductDetailBo(currentDeductDetailBo);
        // 更新数据库
        manualDeductTaskRepository.updateManualDeductTask(manualDeductTaskContext.getManualDeductTaskBo(), currentDeductTag);
        log.info("requestSerial[{}]deductNo[{}], 开始执行设置当前扣款阶段{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), currentDeductTag);
        return createSuccessProcessResult();
    }


    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.updateDeductTagProcess;
    }
}
