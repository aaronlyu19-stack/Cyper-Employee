package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.LendCardPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 不适用流程：闪付、电商
 *
 * @author liMingLiang
 */
@Service
public class CardDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<LendCardPredicateInput> {

    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;

    @Override
    public LendCardPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        LendCardPredicateInput input = new LendCardPredicateInput();
        assembleCommonForInput(context, input);
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        input.setLendCardBo(Optional.ofNullable(commonInput.getLendCardId()).flatMap(lendCardId -> lendBizCacheProxyService.lendCard(commonInput.getBizSerial(), lendCardId, null)).orElse(null));
        input.setRepayCardBo(Optional.ofNullable(commonInput.getRepayCardId()).flatMap(repayCardId -> lendBizCacheProxyService.repayCard(commonInput.getBizSerial(), repayCardId, null)).orElse(null));
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(LendCardPredicateInput input) {
        bfBizResolverFactory.resolve(input.getCommonInput().getBizType()).dataCheckModuleForCheckCard(input);
        return buildPredicateOutputForPass();
    }
}
