package cn.caijiajia.lendengine.lendapply.service.predicate.impl.base;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;

/**
 * 资方配置校验
 *
 * @author liMingLiang
 */
public abstract class AbstractSimpleLendApplyDefenderForLendCommitService extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<SimpleLendApplyPredicateInput> {

    @Override
    public SimpleLendApplyPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        assembleCommonForInput(context, input);
        return input;
    }
}
