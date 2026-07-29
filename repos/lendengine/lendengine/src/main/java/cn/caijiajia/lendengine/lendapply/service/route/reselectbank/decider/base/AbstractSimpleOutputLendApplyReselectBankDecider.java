package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base;

import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractLendApplyDefenderService;
import cn.caijiajia.lendengine.lendapply.service.predicate.util.CommonPredicateBuilder;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@SuppressWarnings("java:S3038")
public abstract class AbstractSimpleOutputLendApplyReselectBankDecider<T extends SimpleLendApplyReselectBankDecideInput> extends AbstractLendApplyDefenderService<T, SimpleLendApplyPredicateOutput> {

    @Autowired
    protected LendBizCacheProxyService lendBizCacheProxyService;

    @Override
    public abstract T assemblePredicateInput(LendApplyCommitContext context);

    @Override
    public abstract SimpleLendApplyPredicateOutput verify(T input);

    protected void assembleCommonForInput(LendApplyCommitContext context, T input) {
        LendApplyCommitInput lendApplyCommitInput = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        input.setCommonInput(CommonPredicateBuilder.buildCommonInput(lendApplyCommitInput, lendApplyBo));
        input.setLendStepEnum(LendStepEnum.loan_step_end);
    }
}
