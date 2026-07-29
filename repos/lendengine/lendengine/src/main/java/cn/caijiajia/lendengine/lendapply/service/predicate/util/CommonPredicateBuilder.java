package cn.caijiajia.lendengine.lendapply.service.predicate.util;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;

/**
 * @author limingliang
 */
public class CommonPredicateBuilder {

    private CommonPredicateBuilder() {
    }

    public static CommonLendApplyPredicateInput buildCommonInput(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Time time = lendApplyBo.fetchTime();

        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();

        commonInput.setUid(input.getUid());
        commonInput.setBizSerial(input.getBizSerial());
        commonInput.setLendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        commonInput.setStage(BizFlowFieldGetter.stage(input, lendApplyBo));
        commonInput.setLendSource(input.getLendSource());

        commonInput.setBizType(account.getBizType());
        commonInput.setAccountType(account.getAccountType());

        commonInput.setBank(lendRecordDataBo.getBank());
        commonInput.setAssetId(lendRecordDataBo.getAssetId());
        commonInput.setLendCardId(lendRecordDataBo.getLendCardId());
        commonInput.setRepayCardId(lendRecordDataBo.getRepayCardId());

        commonInput.setApplyTime(time.getApplyTime());
        commonInput.setStageOrderNo(lendApplyBo.getStageOrderNo());
        commonInput.setActualAnnualFeeRate(lendRecordDataBo.getActualAnnualFeeRate());
        commonInput.setAnnualFeeRate(lendApplyBo.fetchLendRecordDataBo().getAnnualFeeRate());
        commonInput.setProductCd(input.getProductCd());
        commonInput.setBizTypeTag(input.getBizTypeTag());
        commonInput.setLendType(input.getLendType());
        commonInput.setReSelectBankCount(Integer.parseInt(String.valueOf(lendApplyBo.getExtField().getOrDefault(BizFlowFactEnum.LIGHT_ASSET_REBUILD_COUNT.getKey(), 0))));
        commonInput.setHasUsedEquity(lendApplyBo.fetchEquityInfo().isHasUsedEquity());
        commonInput.setEquityProductClass(lendApplyBo.fetchEquityInfo().getExposeEquityProductClass());
        return commonInput;
    }
}
