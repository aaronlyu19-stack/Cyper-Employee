package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 最小借款金额校验
 *
 * @author liMingLiang
 */
@Service
public class MinLendAmountDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        int minLendAmount = bfBizResolverFactory.resolve(commonInput.getBizType()).dataCheckModuleForFetchMinLendAmount(input);
        if (commonInput.getLendAmount() < minLendAmount) {
            MonitorV2ExceptionUtils.throwExceptionWithMsg(ErrorRspCode.MIN_LEND_AMOUNT_ERROR, BlockedSenceConstants.LOAN_STEP_END_LEND_AMOUNT_CHECK, "抱歉，由于合作方限制您该笔交易不能低于" + LEUtils.toYuan(minLendAmount) + "元");
        }
        return buildPredicateOutputForPass();
    }

}
