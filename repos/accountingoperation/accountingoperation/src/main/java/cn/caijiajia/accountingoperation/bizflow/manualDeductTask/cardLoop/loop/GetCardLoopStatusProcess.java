package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.common.constants.SparklingFact;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.domain.ManualDeductTaskDetailWithBLOBs;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 获取卡轮询状态
 * @Date:Create: in 2024/4/10 18:02
 */
@Service("getCardLoopStatusProcess")
@Slf4j
public class GetCardLoopStatusProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], currentDeductGroup{},获取卡轮询状态", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentDeductGroup().getDeductGroup());
        // 获取所定扣款详情
        List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs = manualDeductTaskRepository.getManualDeductTaskDetailWithBLOBs(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), null, manualDeductTaskContext.getCurrentDeductTag());
        // 查看订单是否都成功了
        boolean allSuccess = manualDeductTaskDetailWithBLOBs.stream().allMatch(manualDeductTaskService::manualDeductTaskDetailSuccess);
        // 当前是最后的扣款组
        CardInfoOutResult.ManualDeductGroup nextManualDeductGroup = manualDeductTaskService.getNextDeductGroup(manualDeductTaskContext.getManualDeductList(), manualDeductTaskContext.getCurrentDeductGroup());
        if (allSuccess || Objects.isNull(nextManualDeductGroup)) {
            // 卡轮询结束 （订单都成功或者扣款组用完）
            processContext.addFact(SparklingFact.CARD_LOOP_END, Indicator.Y.name());
            log.info("requestSerial[{}]deductNo[{}], currentDeductGroup{},卡轮询结束，allSuccess：{}, nextManualDeductGroup:{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentDeductGroup().getDeductGroup(), allSuccess, JSON.toJSONString(nextManualDeductGroup));
        } else {
            // 筛选当前扣款组的明细
            List<ManualDeductTaskDetailWithBLOBs> taskDetailsOfCurrentDeductGroup = manualDeductTaskService.getTaskDetailsOfCurrentDeductGroup(manualDeductTaskDetailWithBLOBs, manualDeductTaskContext.getCurrentDeductGroup());
            List<ManualDeductTaskDetailWithBLOBs> unSuccessDetailList = taskDetailsOfCurrentDeductGroup.stream().filter(e -> !manualDeductTaskService.manualDeductTaskDetailSuccess(e)).collect(Collectors.toList());
            // 将当前扣款组未成功的置为初始化
            manualDeductTaskRepository.updateManualDeductTaskDetailStatus(unSuccessDetailList, ManualDeductTaskStatus.INIT);
            // 换卡继续轮询
            processContext.addFact(SparklingFact.CARD_LOOP_END, Indicator.N.name());
            log.info("requestSerial[{}]deductNo[{}], currentDeductGroup{},卡轮询继续，allSuccess：{}, nextManualDeductGroup:{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentDeductGroup().getDeductGroup(), allSuccess, JSON.toJSONString(nextManualDeductGroup));
        }
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.getCardLoopStatusProcess;
    }
}
