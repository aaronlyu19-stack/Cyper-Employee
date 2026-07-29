package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.api.IBizDecisionReselectBankExtendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.dto.BizDecisionReselectBankExtendReq;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionReselectBankExtendInputOrderNoResolver implements IBizDecisionReselectBankExtendInputResolver {

    @Override
    public String resolve(BizDecisionReselectBankExtendReq req) {
        return req.getLendApplyBo().getStageOrderNo();
    }

    @Override
    public BizDecisionBankRouteElementEnum elementProvided() {
        return BizDecisionBankRouteElementEnum.ORDER_NO;
    }
}
