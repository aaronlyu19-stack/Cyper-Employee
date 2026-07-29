package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070031ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IGrayRouteService grayRouteService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070031;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_TRIAL_STRATEGY, CommonConst.FEE_CALCULATOR_REPAY_TRIAL_V2);
        if(repayContext instanceof  RepayApplyContext && BooleanUtils.isTrue(((RepayApplyContext)repayContext).getRepayTrialV3StrategyUsedFlag())){
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_TRIAL_STRATEGY,CommonConst.FEE_CALCULATOR_REPAY_TRIAL_V3);
        }
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }


    @Override
    public void destroy() {

    }
}
