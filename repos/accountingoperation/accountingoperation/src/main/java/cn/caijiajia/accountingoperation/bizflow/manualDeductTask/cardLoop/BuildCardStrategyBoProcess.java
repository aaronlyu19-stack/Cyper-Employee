package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfo;
import cn.caijiajia.accountingoperation.common.bo.querycard.DeductInfo;
import cn.caijiajia.accountingoperation.common.constants.SparklingFact;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 构建卡策略信息
 * @Date:Create: in 2024/4/8 17:23
 */
@Service("buildCardStrategyBoProcess")
@Slf4j
public class BuildCardStrategyBoProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始构建卡策略信息", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        List<CardInfo> cardInfoList = manualDeductTaskContext.getCardInfos();
        List<DeductInfo> deductInfoList = manualDeductTaskService.convertToDeductInfo(manualDeductTaskContext.getOrderTrialItems(), manualDeductTaskContext.getBillTrialItem());
        Checker.checkAndThrowException(CollectionUtils.isEmpty(deductInfoList), "未找到待还分期");
        Checker.checkAndThrowException(CollectionUtils.isEmpty(cardInfoList), "未找到可用卡");
        processContext.addFact(SparklingFact.CARD_INFO_LIST, cardInfoList);
        processContext.addFact(SparklingFact.DEDUCT_INFO_LIST, deductInfoList);
        processContext.addFact(SparklingFact.UID, manualDeductTaskContext.getUid());
        log.info("requestSerial[{}]deductNo[{}], 卡策略请求信息[cardInfoList：{}， deductInfoList：{}]", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), JSON.toJSONString(cardInfoList), JSON.toJSONString(deductInfoList));
        // 记录调用策略前的时间
        manualDeductTaskContext.setCallStrategyStartTime(System.currentTimeMillis());
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.buildCardStrategyBoProcess;
    }

    @Override
    protected void handExceptionBizStatus(ManualDeductTaskContext context, Exception exception) {
        log.warn("buildCardStrategyBoProcess error", exception);
        manualDeductTaskService.updateManualDeductTaskFail(context.getRequestSerial(), context.getDeductNo(), exception);
    }


}
