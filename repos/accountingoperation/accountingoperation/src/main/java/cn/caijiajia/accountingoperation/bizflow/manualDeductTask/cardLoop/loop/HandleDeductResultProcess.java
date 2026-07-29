package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskDetailBo;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.common.constants.SparklingFact;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.DeductExeTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description: 扣款结果处理
 * @Date:Create: in 2024/4/10 18:02
 */
@Service("handleDeductResultProcess")
@Slf4j
public class HandleDeductResultProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;


    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}]orderNo[{}], currentSubmitDeductNo{},扣款结果处理", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(),manualDeductTaskContext.getCurrentManualDeductTaskDetailBo().getOrderNo(), manualDeductTaskContext.getCurrentSubmitDeductNo());
        ManualDeductTaskDetailBo currentManualDeductTaskDetailBo = manualDeductTaskContext.getCurrentManualDeductTaskDetailBo();
        ManualDeductTaskStatus currentTaskDetailStatus = manualDeductTaskContext.getCurrentTaskDetailStatus();
        // 更新扣款明细状态
        manualDeductTaskRepository.updateManualDeductTaskDetailStatus(currentManualDeductTaskDetailBo.getRequestSerial(), currentManualDeductTaskDetailBo.getDeductNo(), currentManualDeductTaskDetailBo.getBizserial(), currentManualDeductTaskDetailBo.getDeductTag(), currentTaskDetailStatus);
        manualDeductTaskService.updateSplitFactBoInfo(currentManualDeductTaskDetailBo.getOrderNo(), manualDeductTaskContext,currentTaskDetailStatus);
        CardInfoOutResult.ManualDeductGroup currentDeductGroup = manualDeductTaskContext.getCurrentDeductGroup();
        String deductExeType = currentDeductGroup.getDeductExeType();
        if (ManualDeductTaskStatus.FAILURE == currentTaskDetailStatus && DeductExeTypeEnum.STOP_ON_DEDUCT_FAIL.getCode().equals(deductExeType)) {
            // 失败即停止
            processContext.addFact(SparklingFact.CARD_STOP, Indicator.Y.name());
        } else {
            // 失败即停止
            processContext.addFact(SparklingFact.CARD_STOP,  Indicator.N.name());
        }
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.handleDeductResultProcess;
    }
}
