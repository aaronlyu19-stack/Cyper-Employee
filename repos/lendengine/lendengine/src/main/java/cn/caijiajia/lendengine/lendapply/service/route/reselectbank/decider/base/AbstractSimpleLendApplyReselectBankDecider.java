package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;

/**
 * 资方配置校验
 *
 * @author liMingLiang
 */
public abstract class AbstractSimpleLendApplyReselectBankDecider extends AbstractSimpleOutputLendApplyReselectBankDecider<SimpleLendApplyReselectBankDecideInput> {

    @Override
    public SimpleLendApplyReselectBankDecideInput assemblePredicateInput(LendApplyCommitContext context) {
        SimpleLendApplyReselectBankDecideInput input = new SimpleLendApplyReselectBankDecideInput();
        assembleCommonForInput(context, input);
        return input;
    }
}
