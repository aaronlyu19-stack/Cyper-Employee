package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @program: accountingoperation-parent
 * @description: 结清还款是否继续
 * @author: moruihai
 * @create: 2021-08-10 17:18
 **/


@Service("manualDeductUnDueContinueProcess")
@Slf4j
public class ManualDeductUnDueContinueProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        if(Indicator.Y.name().equals(manualDeductContext.getContinueDeduct())){
            return createSuccessProcessFlag(processContext, AccountingoperationConstants.CONTINUEDEDUCT, Indicator.Y.name());
        }
        return createSuccessProcessFlag(processContext,AccountingoperationConstants.CONTINUEDEDUCT,Indicator.N.name());
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitWaitResultProcess;
    }
}
