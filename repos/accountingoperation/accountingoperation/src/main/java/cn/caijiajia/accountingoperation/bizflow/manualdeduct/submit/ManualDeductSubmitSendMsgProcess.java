package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @program: accountingoperation-parent
 * @description: 发送扣款结果消息
 * @author: moruihai
 * @create: 2021-08-03 11:28
 **/

@Service("manualDeductSubmitSendMsgProcess")
@Slf4j
public class ManualDeductSubmitSendMsgProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

   @Autowired
   private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        if(BooleanUtils.isTrue(manualDeductContext.isHasDeductUpdate())){
            manualDeductCommonService.sendDeductMsg(manualDeductContext.getUid(),
                    manualDeductContext.getSceneCode(),
                    manualDeductContext.getSubmitReq().getDeductCardId(),
                    manualDeductContext.getRepayApplyResultResp(),
                    TradeTypeEnum.ORDER);
        }

        return createSuccessProcessResult();
    }

        @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitSendMsgProcess;
    }

}
