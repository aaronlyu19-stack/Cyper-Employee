package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.api.IBizDecisionNetworkProxyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.constants.BizDecisionNetworkProxyElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyParamReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author limingliang
 */
@Service
public class BizDecisionNetworkProxyInputUidResolver implements IBizDecisionNetworkProxyInputResolver {

    @Override
    public String resolve(BizDecisionNetworkProxyParamReq req) {
        return Objects.requireNonNull(StringUtils.trimToNull(req.getUid()), "uid 不能为空");
    }

    @Override
    public BizDecisionNetworkProxyElementEnum elementProvided() {
        return BizDecisionNetworkProxyElementEnum.UID;
    }
}
