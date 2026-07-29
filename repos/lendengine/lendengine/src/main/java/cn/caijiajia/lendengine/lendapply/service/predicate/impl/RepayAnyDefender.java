package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.RepayAnyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ILendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 还款方式校验
 *
 * @author liMingLiang
 */
@Service
public class RepayAnyDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<RepayAnyPredicateInput> implements ILendApplyDefenderForReselectBankService<RepayAnyPredicateInput> {

    @Autowired
    protected LendengineFunctions lendengineFunctions;

    @Override
    public RepayAnyPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        RepayAnyPredicateInput input = new RepayAnyPredicateInput();
        assembleCommonForInput(context, input);
        input.setBizTypeTag(context.getInput().getBizTypeTag());
        return input;
    }

    @Override
    public RepayAnyPredicateInput assemblePredicateInputAfterReselectBank(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        RepayAnyPredicateInput predicateInput = new RepayAnyPredicateInput();
        assemblePredicateInputAfterReselectBankCommon(predicateInput, input, lendApplyBo);
        predicateInput.setBizTypeTag(input.getBizTypeTag());
        return predicateInput;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(RepayAnyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        boolean b = BizTypeTag.hasRepayAnyTag(input.getBizTypeTag());
        boolean support = lendengineFunctions.isRepayTypeCanSupport(b ? RepaymentEnum.ANY_REPAY.name() : null, input.getCommonInput().getProductCd(), commonInput.getBank(), commonInput.getAssetId());
        if (b && !support) {
            support = !lendengineFunctions.isProductNotSupportBank(BizTypeTag.REPAY_ANY, commonInput.getBank(), commonInput.getAssetId());
        }
        if (!support) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.REPAY_TYPE_NOT_SUPPORT, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR);
        }
        return buildPredicateOutputForPass();
    }
}
