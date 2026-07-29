package cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.LendCardPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.IBfBizResolver;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BfFlashPayResolver extends BfBizCommonResolver implements IBfBizResolver {

    @Override
    public Set<BizTypeCode> bizTypeCodeSet() {
        return Sets.newHashSet(BizTypeCode.FLASH_PAY, BizTypeCode.FLASH_PAY_EMPLOYEE);
    }

    @Override
    public void dataAssembleModuleForLendRecord(LendApplyCommitInput input, LendApplyBo lendApplyBo, String flowScene) {
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        lendRecordData.setUserAccType(UserAccTypeCode.HEAVY_ASSET);
        lendRecordData.setAnnualFeeRate(calcAnnualFeeRateOnlyOnce(input, lendApplyBo));
        updateForTradeFullMinusCoupon(lendApplyBo, input, flowScene);
        lendRecordData.setActualAnnualFeeRate(calcActualAnnualFeeRate(lendApplyBo, input, flowScene));
        lendRecordData.setLendCardId(null);
        lendRecordData.setRepayCardId(null);
    }

    @Override
    public void dataCheckModuleForCheckCard(LendCardPredicateInput input) {
        throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, input.getCommonInput().getBizType());
    }

    @Override
    public void processBeforeRecordMakeFailureModule(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        lendApplyBo.fetchFlashPay().setCallbackResolved(Boolean.TRUE);
    }

    @Override
    public int dataCheckModuleForFetchMinLendAmount(SimpleLendApplyPredicateInput input) {
        throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, input.getCommonInput().getBizType());
    }

}
