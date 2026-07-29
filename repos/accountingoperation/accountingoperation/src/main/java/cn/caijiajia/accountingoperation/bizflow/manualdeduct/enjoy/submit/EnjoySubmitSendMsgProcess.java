package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 提交扣款流程-发送扣款消息-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:28 下午
 */
@Slf4j
@Service("enjoySubmitSendMsgProcess")
public class EnjoySubmitSendMsgProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("提交扣款流程-发送扣款消息-节点, enjoySubmitSendMsgProcess = {}", processContext.getBizSerial());
        if (BooleanUtils.isTrue(enjoyManualDeductContext.getHasDeductUpdate())) {
            manualDeductCommonService.sendDeductMsg(enjoyManualDeductContext.getUid(),
                    enjoyManualDeductContext.getSceneCode(),
                    enjoyManualDeductContext.getSubmitReq().getDeductCardId(),
                    enjoyManualDeductContext.getRepayApplyResultResp(),
                    TradeTypeEnum.STMT);
        }
        return createSuccessProcessResult();
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoySubmitSendMsgProcess;
    }
}