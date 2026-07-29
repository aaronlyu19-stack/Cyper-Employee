package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 借款金额整十整百校验
 *
 * @author liMingLiang
 */
@Service
public class LendAmountLegalityDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    protected LendengineFunctions functions;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        LendStepEnum lendStepEnum = input.getLendStepEnum();
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        functions.checkLendAmount(commonInput.getBank(), commonInput.getAssetId(), commonInput.getLendAmount(), lendStepEnum);
        return buildPredicateOutputForPass();
    }
}
