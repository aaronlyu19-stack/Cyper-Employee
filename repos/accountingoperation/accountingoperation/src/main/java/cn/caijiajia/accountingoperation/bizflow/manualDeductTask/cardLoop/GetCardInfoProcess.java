package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop;

/**
 * @Author: Xia Yu
 * @Description: 获取卡信息
 * @Date:Create: in 2024/4/8 17:11
 */

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.CardInfoService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("getCardInfoProcess")
@Slf4j
public class GetCardInfoProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private CardInfoService cardInfoService;

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始获取卡信息", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        // 用户1所有卡信息
        List<CardInfo> cardInfos = cardInfoService.queryCardInfos(manualDeductTaskContext.getUid());
        manualDeductTaskContext.setCardInfos(cardInfos);
        log.info("requestSerial[{}]deductNo[{}], 卡信息[{}]", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), JSON.toJSONString(cardInfos));
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.getCardInfoProcess;
    }

    @Override
    protected void handExceptionBizStatus(ManualDeductTaskContext context, Exception exception) {
        log.error("getCardInfoProcess error", exception);
        manualDeductTaskService.updateManualDeductTaskFail(context.getRequestSerial(), context.getDeductNo(), exception);
    }
}
