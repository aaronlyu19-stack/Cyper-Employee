package cn.caijiajia.feecalculator.service.process;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;

public abstract class AbstractLendBizFlowService extends BaseBizFlowProcess<LoanTrialContext> {

    @Override
    protected ProcessResult doProcess(ProcessContext<LoanTrialContext> processContext, LoanTrialContext loanTrialContext) {
        return null;
    }


}
