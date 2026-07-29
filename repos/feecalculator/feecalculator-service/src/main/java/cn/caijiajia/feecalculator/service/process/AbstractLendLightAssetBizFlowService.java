package cn.caijiajia.feecalculator.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialLightAssetContext;

public abstract class AbstractLendLightAssetBizFlowService extends BaseBizFlowProcess<LoanTrialLightAssetContext> {

    @Override
    protected ProcessResult doProcess(ProcessContext<LoanTrialLightAssetContext> processContext, LoanTrialLightAssetContext loanTrialContext) {
            return null;
    }

}