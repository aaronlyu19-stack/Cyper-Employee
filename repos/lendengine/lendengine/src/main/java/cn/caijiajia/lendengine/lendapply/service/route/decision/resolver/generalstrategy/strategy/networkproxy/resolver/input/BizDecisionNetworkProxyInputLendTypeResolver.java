package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.resolver.input;

import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.api.IBizDecisionNetworkProxyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.constants.BizDecisionNetworkProxyElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyParamReq;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizDecisionNetworkProxyInputLendTypeResolver implements IBizDecisionNetworkProxyInputResolver {

    @Override
    public String resolve(BizDecisionNetworkProxyParamReq req) {
        if (req.getLendType() == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("网络代理决策入参有误，LendType不能为空", req));
            return LendTypeCode.LOAN.name();
        }
        return req.getLendType().name();
    }

    @Override
    public BizDecisionNetworkProxyElementEnum elementProvided() {
        return BizDecisionNetworkProxyElementEnum.LEND_TYPE;
    }
}
