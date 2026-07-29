package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductTaskDetailWithBLOBs;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 处理结果
 * @Date:Create: in 2024/4/15 13:53
 */
@Service("handleResultProcess")
@Slf4j
public class HandleResultProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始执行处理结果", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        // 将未处理的扣款详情置为失败
        manualDeductTaskRepository.updateManualDeductTaskDetailFail(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentDeductTag(), ManualDeductTaskStatus.FAILURE);
        // 获取所有扣款详情
        List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs = manualDeductTaskRepository.getManualDeductTaskDetailWithBLOBs(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), null, manualDeductTaskContext.getCurrentDeductTag());
        ManualDeductTaskStatus manualDeductTaskStatus = null;
        // 查看订单是否都成功了
        boolean allSuccess = manualDeductTaskDetailWithBLOBs.stream().allMatch(manualDeductTaskService::manualDeductTaskDetailSuccess);
        boolean anyMatch = manualDeductTaskDetailWithBLOBs.stream().anyMatch(manualDeductTaskService::manualDeductTaskDetailSuccess);
        if (allSuccess) {
            manualDeductTaskStatus = ManualDeductTaskStatus.SUCCESS;
        } else if (anyMatch) {
            manualDeductTaskStatus = ManualDeductTaskStatus.PART_SUCCESS;
        } else {
            manualDeductTaskStatus = ManualDeductTaskStatus.FAILURE;
            // 失败人工扣款响应
            if (ManualDeductRequestTypeEnum.MANUAL_DEDUCT == manualDeductTaskContext.getRequestType()) {
                manualDeductTaskService.failManualDeductionAresSubmitResp(manualDeductTaskContext.getManualDeductionAresSubmitResp(), manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
            }
        }
        log.info("requestSerial[{}]deductNo[{}], 处理结果manualDeductTaskStatus:{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskStatus);
        manualDeductTaskContext.setCurrentTaskDetailStatus(manualDeductTaskStatus);
        manualDeductTaskRepository.updateManualDeductTaskStatus(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskStatus, null, null);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.handleResultProcess;
    }
}
