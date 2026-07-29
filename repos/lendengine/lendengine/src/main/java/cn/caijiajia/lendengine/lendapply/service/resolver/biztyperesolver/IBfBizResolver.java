package cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.LendCardPredicateInput;

import java.util.Set;

/**
 * @author limingliang
 */
public interface IBfBizResolver {

    Set<BizTypeCode> bizTypeCodeSet();

    void dataAssembleModuleForLendRecord(LendApplyCommitInput input, LendApplyBo lendApplyBo, String flowScene);

    void dataAssembleModuleForAssembleExtend(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    int dataCheckModuleForFetchMinLendAmount(SimpleLendApplyPredicateInput input);

    void dataCheckModuleForCheckCard(LendCardPredicateInput input);

    void processBeforeRecordMakeFailureModule(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    void refreshPricingAndFeeRate(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    void refreshActualAnnualFeeRate(LendApplyCommitInput input, LendApplyBo lendApplyBo);

}
