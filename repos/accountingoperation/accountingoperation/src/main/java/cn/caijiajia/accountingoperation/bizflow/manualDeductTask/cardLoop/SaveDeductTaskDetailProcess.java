package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.LogMonitorKeyEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductTaskDetailWithBLOBs;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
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
 * @Description: 保存试算结果和卡策略信息
 * @Date:Create: in 2024/4/9 09:53
 */
@Service("saveDeductTaskDetailProcess")
@Slf4j
public class SaveDeductTaskDetailProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {
    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        // 记录策略调用时间
        LogMonitorUtils.bizflowLogMonitor(LogMonitorKeyEnum.CALL_STRATEGY_TIME_CONSUME, manualDeductTaskContext.getCallStrategyStartTime());
        log.info("requestSerial[{}]deductNo[{}], 开始执行保存试算结果和卡策略信息", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        // 解析卡策略结果
        manualDeductTaskService.parseCardStrategyResult(processContext, manualDeductTaskContext);
        // 保存卡策略信息
        manualDeductTaskRepository.saveCardStrategyInfo(manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext);
        // 组装扣款详情
        List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs = manualDeductTaskService.buildManualDeductTaskDetail(manualDeductTaskContext);
        // 保存扣款详情
        manualDeductTaskRepository.saveManualDeductTaskDetail(manualDeductTaskDetailWithBLOBs);
        // 如果是一键扣款就异步结果处理
        if (ManualDeductRequestTypeEnum.MANUAL_DEDUCT == manualDeductTaskContext.getRequestType()) {
            manualDeductTaskService.handleManualDeductionAresSubmitResp(manualDeductTaskDetailWithBLOBs, manualDeductTaskContext);
        }
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.saveDeductTaskDetailProcess;
    }

    @Override
    protected void handExceptionBizStatus(ManualDeductTaskContext context, Exception exception) {
        log.error("saveDeductTaskDetailProcess error", exception);
        manualDeductTaskService.updateManualDeductTaskFail(context.getRequestSerial(), context.getDeductNo(), exception);
    }
}

