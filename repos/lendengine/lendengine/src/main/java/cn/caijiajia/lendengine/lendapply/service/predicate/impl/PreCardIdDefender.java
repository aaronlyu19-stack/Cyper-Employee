package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * pre card id 校验
 *
 * @Auther: houjun
 * @Date: 2021/8/24 下午4:27
 * @Description:
 */
@Service
public class PreCardIdDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {
    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        if (LEUtils.isPreCard(commonInput.getLendCardId())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_CARD_ID_WITH_PRE, commonInput.getLendCardId());
        }
        if (LEUtils.isPreCard(commonInput.getRepayCardId())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REPAY_CARD_ID_WITH_PRE, commonInput.getRepayCardId());
        }
        return buildPredicateOutputForPass();
    }
}
