package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductTaskDetailWithBLOBs;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 卡订单下状态为INIT的全部失败
 * @Date:Create: in 2024/4/10 18:14
 */
@Service("handleCardStopProcess")
@Slf4j
public class HandleCardStopProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;
    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], currentDeductGroup{},卡订单全部失败", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentDeductGroup().getDeductGroup());
        // 获取当前组初于初始化状态的扣款详情
        List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs = manualDeductTaskRepository.getManualDeductTaskDetailWithBLOBs(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), ManualDeductTaskStatus.INIT, manualDeductTaskContext.getCurrentDeductTag());
        // 筛选当前扣款组的明细
        List<ManualDeductTaskDetailWithBLOBs> taskDetailsOfCurrentDeductGroup = manualDeductTaskService.getTaskDetailsOfCurrentDeductGroup(manualDeductTaskDetailWithBLOBs, manualDeductTaskContext.getCurrentDeductGroup());
        // 将扣款详情置为失败
        if (CollectionUtils.isNotEmpty(taskDetailsOfCurrentDeductGroup)) {
            manualDeductTaskRepository.updateManualDeductTaskDetailStatus(taskDetailsOfCurrentDeductGroup, ManualDeductTaskStatus.FAILURE);
        }
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.handleCardStopProcess;
    }
}
