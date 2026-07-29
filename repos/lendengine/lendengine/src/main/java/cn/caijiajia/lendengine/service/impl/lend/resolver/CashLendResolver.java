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
import java.util.Objects;

/**
 * 现金贷
 *
 * @Auther: houjun
 * @Date: 2018/5/17 18:31
 * @Description:
 */
@Service("cashLendResolver")
public class CashLendResolver extends AbstractCommonLendResolver implements ILendResolver {

    @Override
    public UserLendData getUserLendData(UserLendDataInput input) {
        UserLendData userLendData = super.getUserLendData(input);
        List<LendPurpose> lendPurposes = userLendData.getLendPurpose();
        //现金贷默认借款用途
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

        if (Objects.equals(CardType.DEBIT.name(), input.getLendCard().getCardType()) == false) {   //现金贷借款卡和还款卡是同一张卡
            throw ExceptionUtils.newClientException(ErrorRspCode.CARD_TYPE_NOT_SUPPORT);
        }
    }

    @Override
    protected void assembleSubmitLendApply(LendApplyInput input) {
        super.assembleSubmitLendApply(input);
        //现金贷通卡进出
        input.setRepayCardId(input.getLendCardId());   //现金贷 同卡进出
    }

    @Override
    protected BizTypeCode getBizType(String bizType) {    //largeLoan也走CASH,不能直接BizTypeCode.valueOf(bizType) ,注意要兼容largeLoan
        return BizTypeCode.CASH;
    }

}
