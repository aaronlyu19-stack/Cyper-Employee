package cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.LendCardPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.IBfBizResolver;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

/**
 * @author limingliang
 */
@Service
public class BfCashResolver extends BfBizCommonResolver implements IBfBizResolver {

    @Override
    public Set<BizTypeCode> bizTypeCodeSet() {
        return Sets.newHashSet(
                BizTypeCode.CASH,
                BizTypeCode.HUGE_LOAN,
                BizTypeCode.HUGE_LOAN_OFFLINE,
                BizTypeCode.BUSINESS_LOAN,
                BizTypeCode.TRIAL_FUND
        );
    }

    @Override
    public void dataAssembleModuleForAssembleExtend(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        super.dataAssembleModuleForAssembleExtend(input, lendApplyBo);
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        lendRecordDataBo.setRepayCardId(Preconditions.checkNotNull(lendRecordDataBo.getLendCardId()));
    }

    @Override
    public void dataCheckModuleForCheckCard(LendCardPredicateInput input) {
        super.dataCheckModuleForCheckCard(input);
        CardBo lendCardBo = input.getLendCardBo();
        // 现金分期借款卡和还款卡是同一张卡
        if (!Objects.equals(CardType.DEBIT.name(), lendCardBo.getCardType())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.CARD_TYPE_NOT_SUPPORT);
        }
    }
}
