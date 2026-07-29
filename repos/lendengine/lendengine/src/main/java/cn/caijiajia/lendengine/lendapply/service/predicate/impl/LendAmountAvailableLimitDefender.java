package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.LendAmountPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 借款金额可用额度校验
 * 适用流程：闪付、电商
 *
 * @author liMingLiang
 */
@Service
public class LendAmountAvailableLimitDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<LendAmountPredicateInput> {

    @Autowired
    protected LendengineFunctions functions;

    @Override
    public LendAmountPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        LendAmountPredicateInput input = new LendAmountPredicateInput();
        assembleCommonForInput(context, input);
        input.setPreAvailableLimit(context.getLendApplyBo().fetchAccount().getPreAvailableLimit());
        input.setLendType(context.getInput().getLendType());
        //对客额度
        input.setCustomerAvailableLimit(context.getLendApplyBo().fetchAccount().getCustomerAvailableLimit());
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(LendAmountPredicateInput input) {
        if (LendTypeCode.isLightPreLoan(input.getLendType())) {
            return buildPredicateOutputForPass();
        }
        LendStepEnum lendStepEnum = input.getLendStepEnum();
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        checkLimit(commonInput.getLendAmount(), input.getPreAvailableLimit(), lendStepEnum, input.getCustomerAvailableLimit());
        return buildPredicateOutputForPass();
    }

    private void checkLimit(Integer principle, Integer availableLimit, LendStepEnum lendStepEnum, Integer customerAvailableLimit) {
        // 借款金额大于可用额度
        if (principle > availableLimit) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.EXCEED_LIMIT, calcSeqNo(lendStepEnum));
        }
    }

    private Integer calcSeqNo(LendStepEnum lendStepEnum) {
        Integer seqNo = null;
        if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
            seqNo = BlockedSenceConstants.LOAN_STEP_END_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT;
        } else if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
            seqNo = BlockedSenceConstants.LOAN_STEP_THREE_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT;
        }
        return seqNo;
    }
}
