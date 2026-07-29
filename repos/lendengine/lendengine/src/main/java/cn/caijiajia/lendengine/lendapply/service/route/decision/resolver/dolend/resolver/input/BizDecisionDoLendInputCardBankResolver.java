package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.loanutil.bo.CardBo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * productCd输入项构建
 *
 * @author fuxiaofei
 * at 2022/6/22 2:03 下午
 */
@Service
public class BizDecisionDoLendInputCardBankResolver implements IBizDecisionDoLendInputResolver {

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionDoLendElementEnum.CARD_BANK;
    }

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        LendApplyCommitInput input = req.getInput();
        if (StringUtils.isBlank(input.getLendCardId())) {
            return null;
        }
        CardBo lendCard = lendBizCacheProxyService.safetyLendCard(input.getBizSerial(), input.getLendCardId(), null);
        return lendCard.getBankName();
    }
}
