package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.api.IBizDecisionCommonLendRouteInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.dto.BizDecisionCommonLendRouteReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionBankRouteInputStageResolver implements IBizDecisionCommonLendRouteInputResolver {

    @Override
    public String resolve(BizDecisionCommonLendRouteReq req) {
        return String.valueOf(req.getStage());
    }

    @Override
    public BizDecisionBankRouteElementEnum elementProvided() {
        return BizDecisionBankRouteElementEnum.STAGE;
    }
}
