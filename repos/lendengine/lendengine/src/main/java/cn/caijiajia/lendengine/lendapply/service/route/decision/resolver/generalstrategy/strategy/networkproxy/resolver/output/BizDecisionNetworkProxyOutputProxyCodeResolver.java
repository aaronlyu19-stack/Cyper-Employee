package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.resolver.output;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.constants.BizDecisionNetworkProxyElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyCodeResp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionNetworkProxyOutputProxyCodeResolver implements IBizDecisionElementOutputResolver<BizDecisionNetworkProxyCodeResp> {

    @Override
    public BizDecisionNetworkProxyCodeResp resolve(Object value) {
        if (value == null) {
            return BizDecisionNetworkProxyCodeResp.failed("网络代理编码为空");
        }
        String rawValue = value.toString();
        if (StringUtils.isBlank(rawValue)) {
            return BizDecisionNetworkProxyCodeResp.failed("网络代理编码为空字符串");
        }

        return BizDecisionNetworkProxyCodeResp.success(rawValue);
    }

    @Override
    public BizDecisionNetworkProxyElementEnum elementProvided() {
        return BizDecisionNetworkProxyElementEnum.PROXY_CODE;
    }
}
