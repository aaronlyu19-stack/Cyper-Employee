package cn.caijiajia.lendengine.lendapply.service.predicate.impl.base;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendCommitPredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;

/**
 * @author liMingLiang
 */
public abstract class AbstractLendApplyDefenderService<T extends SimpleLendApplyPredicateInput, R extends SimpleLendApplyPredicateOutput> implements ILendCommitPredicate<LendApplyCommitContext, T, R> {
}
