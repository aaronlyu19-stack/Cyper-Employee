package cn.caijiajia.lendengine.lendapply.service.predicate.impl.base;

import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendBasePredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;

/**
 * @author liMingLiang
 */
public interface ILendApplyDefenderForReselectBankService<T extends SimpleLendApplyPredicateInput> extends ILendBasePredicate<T, SimpleLendApplyPredicateOutput> {

    T assemblePredicateInputAfterReselectBank(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    default void assemblePredicateInputAfterReselectBankCommon(T predicateInput, LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        predicateInput.setCommonInput(buildCommonInputAfterReselectBank(input, lendApplyBo));
        predicateInput.setLendStepEnum(LendStepEnum.loan_step_end);
    }

    default CommonLendApplyPredicateInput buildCommonInputAfterReselectBank(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.BankRoute bankRoute = lendApplyBo.fetchBankRoute();

        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();

        commonInput.setUid(input.getUid());
        commonInput.setBizSerial(input.getBizSerial());
        commonInput.setLendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        commonInput.setStage(BizFlowFieldGetter.stage(input, lendApplyBo));
        commonInput.setLendSource(input.getLendSource());

        commonInput.setBizType(account.getBizType());
        commonInput.setAccountType(account.getAccountType());

        SimpleBankInfo bankInfo = bankRoute.getBankInfo();
        if (bankInfo != null) {
            commonInput.setBank(bankInfo.getBank());
            commonInput.setAssetId(bankInfo.getAssetId());
        }
        commonInput.setActualAnnualFeeRate(lendApplyBo.fetchLendRecordDataBo().getActualAnnualFeeRate());
        commonInput.setAnnualFeeRate(lendApplyBo.fetchLendRecordDataBo().getAnnualFeeRate());
        commonInput.setProductCd(input.getProductCd());
        commonInput.setBizTypeTag(input.getBizTypeTag());
        commonInput.setHasUsedEquity(lendApplyBo.fetchEquityInfo().isHasUsedEquity());
        commonInput.setEquityProductClass(lendApplyBo.fetchEquityInfo().getExposeEquityProductClass());
        return commonInput;
    }
}
