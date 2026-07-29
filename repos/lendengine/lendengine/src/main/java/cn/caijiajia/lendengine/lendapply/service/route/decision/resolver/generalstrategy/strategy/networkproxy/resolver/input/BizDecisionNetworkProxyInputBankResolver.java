package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.resolver.input;

import cn.caijiajia.lendengine.constant.LendTypeCode;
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
public class BizDecisionNetworkProxyInputBankResolver implements IBizDecisionNetworkProxyInputResolver {

    @Override
    public String resolve(BizDecisionNetworkProxyParamReq req) {
        if (req.getLendType() == LendTypeCode.PRELOAN) {
            return null;
        }
        return Objects.requireNonNull(StringUtils.trimToNull(req.getBank()), "bank 不能为空");
    }

    @Override
    public BizDecisionNetworkProxyElementEnum elementProvided() {
        return BizDecisionNetworkProxyElementEnum.BANK;
    }
}
