package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.api.IBizDecisionCommonLendRouteInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.dto.BizDecisionCommonLendRouteReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionBankRouteInputChannelResolver implements IBizDecisionCommonLendRouteInputResolver {

    @Override
    public String resolve(BizDecisionCommonLendRouteReq req) {
        return LendSourceService.getChannel(req.getLendSource());
    }

    @Override
    public BizDecisionBankRouteElementEnum elementProvided() {
        return BizDecisionBankRouteElementEnum.CHANNEL;
    }
}
