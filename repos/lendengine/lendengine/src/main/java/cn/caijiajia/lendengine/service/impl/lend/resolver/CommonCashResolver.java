package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyResult;
import cn.caijiajia.lendengine.service.lend.bo.UserLendData;
import cn.caijiajia.lendengine.service.lend.bo.UserLendDataInput;
import cn.caijiajia.lendengine.service.lend.resolver.ILendResolver;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 通用现金Resolver
 *
 * @Auther: guoxijin
 * @Date: 2019/1/09 14:31
 * @Description:
 */
@Service("commonCashResolver")
public class CommonCashResolver extends AbstractCommonLendResolver implements ILendResolver {

    @Override
    public UserLendData getUserLendData(UserLendDataInput input) {
        UserLendData userLendData = super.getUserLendData(input);
        List<LendPurpose> lendPurposes = userLendData.getLendPurpose();
        // 默认借款用途
        if (CollectionUtils.isEmpty(lendPurposes)) {
            userLendData.setLendPurpose(configs.getCashLoanProposes());
        }
        return userLendData;
    }

    @Override
    public LendApplyResult submitLendApply(LendApplyInput lendInput) {
        LendApplyResult lendApplyResult = super.submitLendApply(lendInput);
        setContract(lendApplyResult, lendInput.getAssetBank(), lendInput.getAssetProductId());
        return lendApplyResult;
    }

    @Override
    protected void checkForSubmitLendApply(LendApplyInput input) {
        super.checkForSubmitLendApply(input);
        // 借款卡和还款卡是同一张卡，同现金分期
        if (!CardType.DEBIT.name().equals(input.getLendCard().getCardType())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.CARD_TYPE_NOT_SUPPORT);
        }
    }

    @Override
    protected void assembleSubmitLendApply(LendApplyInput input) {
        super.assembleSubmitLendApply(input);
        // 同卡进出
        input.setRepayCardId(input.getLendCardId());
    }

    @Override
    protected BizTypeCode getBizType(String bizType) {
        if (BizTypeCode.isHugeLoan(bizType)) {
            return BizTypeCode.HUGE_LOAN;
        } else if (BizTypeCode.isHugeLoanOffLine(bizType)) {
            return BizTypeCode.HUGE_LOAN_OFFLINE;
        } else if (BizTypeCode.isLargeLoan(bizType)) {
            return BizTypeCode.CASH;
        }
        if (BizTypeCode.isBusinessLoan(bizType)) {
            return BizTypeCode.BUSINESS_LOAN;
        }
        if (BizTypeCode.isTrialFund(bizType)) {
            return BizTypeCode.TRIAL_FUND;
        }
        return null;
    }
}
