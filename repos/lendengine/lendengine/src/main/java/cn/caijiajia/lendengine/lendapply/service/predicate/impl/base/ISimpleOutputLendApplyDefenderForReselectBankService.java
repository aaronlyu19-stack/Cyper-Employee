package cn.caijiajia.lendengine.lendapply.service.predicate.impl.base;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;

/**
 * @author liMingLiang
 */
public interface ISimpleOutputLendApplyDefenderForReselectBankService extends ILendApplyDefenderForReselectBankService<SimpleLendApplyPredicateInput> {

    @Override
    default SimpleLendApplyPredicateInput assemblePredicateInputAfterReselectBank(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        SimpleLendApplyPredicateInput predicateInput = new SimpleLendApplyPredicateInput();
        assemblePredicateInputAfterReselectBankCommon(predicateInput, input, lendApplyBo);
        return predicateInput;
    }
}
