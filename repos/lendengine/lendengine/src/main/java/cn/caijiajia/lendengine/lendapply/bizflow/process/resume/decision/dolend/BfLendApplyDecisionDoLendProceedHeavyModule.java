package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendCommitPredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_PROCEED)
public class BfLendApplyDecisionDoLendProceedHeavyModule extends BfLendApplyDecisionDoLendProceedModule {

    @Override
    public List<ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput>> getPredicateServiceList() {
        return Lists.newArrayList(
                fundFeeLimitDefender,
                fundStageFeeRateDefender,
                fundSupportProductAndSourceDefender,
                fundSupportEquityDefender
        );
    }
}
