package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @Author: Xia Yu
 * @Description: 设置扣款组
 * @Date:Create: in 2024/4/10 16:38
 */
@Service("setCardGroupProcess")
@Slf4j
public class SetCardGroupProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {


    @Autowired
    private ManualDeductTaskService manualDeductTaskService;


    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;


    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始设置扣款组", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        List<CardInfoOutResult.ManualDeductGroup> manualDeductGroupList = manualDeductTaskContext.getManualDeductList();
        CardInfoOutResult.ManualDeductGroup nextManualDeductGroup = null;
        // 获取当前的扣款组
        CardInfoOutResult.ManualDeductGroup currentDeductGroup = manualDeductTaskService.getCurrentDeductGroup(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        // 如果是空就选第一个
        if (Objects.isNull(currentDeductGroup)) {
             nextManualDeductGroup = manualDeductGroupList.get(0);
        } else {
            //遍历获取下一个扣款组
            nextManualDeductGroup = manualDeductTaskService.getNextDeductGroup(manualDeductGroupList, currentDeductGroup);
        }
        Checker.checkAndThrowException(Objects.isNull(nextManualDeductGroup), "未获取到下一个扣款组");
        manualDeductTaskContext.setCurrentDeductGroup(nextManualDeductGroup);
        manualDeductTaskRepository.saveCurrentCardStrategyInfo(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), nextManualDeductGroup);
        log.info("requestSerial[{}]deductNo[{}], currentDeductGroup：{}， nextManualDeductGroup：{}]", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), JSON.toJSONString(currentDeductGroup), JSON.toJSONString(nextManualDeductGroup));
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.setCardGroupProcess;
    }
}
