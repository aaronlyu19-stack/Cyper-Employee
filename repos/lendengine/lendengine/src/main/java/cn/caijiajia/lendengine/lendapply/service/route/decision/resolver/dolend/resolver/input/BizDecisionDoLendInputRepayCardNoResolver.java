package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.loanutil.bo.CardBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionDoLendInputRepayCardNoResolver implements IBizDecisionDoLendInputResolver {

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        LendApplyCommitInput input = req.getInput();
        LendApplyBo lendApplyBo = req.getLendApplyBo();
        CardBo repayCard = lendBizCacheProxyService.safetyRepayCard(input.getBizSerial(), lendApplyBo.getLendRecordDataBo().getRepayCardId(), null);
        return repayCard.getCardNo();
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.REPAY_CARD_NO;
    }
}
