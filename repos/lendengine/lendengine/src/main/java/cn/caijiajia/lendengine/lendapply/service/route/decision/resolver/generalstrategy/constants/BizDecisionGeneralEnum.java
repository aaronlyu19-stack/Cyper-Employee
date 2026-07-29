package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IBizDecisionGeneralStrategyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.api.IBizDecisionHoldFuseAutomaticInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.api.IBizDecisionNetworkProxyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.api.IBizDecisionPushHoldInputResolver;
import lombok.Getter;


/**
 * @author limingliang
 */

public enum BizDecisionGeneralEnum {
    /**
     * bizDecisionGeneralEnum
     */
    NETWORK_PROXY("网络代理", IBizDecisionNetworkProxyInputResolver.class),
    HOLD_FUSE_AUTOMATIC("熔断&延迟", IBizDecisionHoldFuseAutomaticInputResolver.class),
    PUSH_HOLD("by客群hold策略", IBizDecisionPushHoldInputResolver.class),
    ;


    @Getter
    private final String caption;

    @Getter
    private final Class<? extends IBizDecisionGeneralStrategyInputResolver<?>> resolverClz;

    BizDecisionGeneralEnum(String caption, Class<? extends IBizDecisionGeneralStrategyInputResolver<?>> resolverClz) {
        this.caption = caption;
        this.resolverClz = resolverClz;
    }

    public static boolean isHoldFuseAutoMatic(BizDecisionGeneralEnum bizDecisionGeneralEnum) {
        return HOLD_FUSE_AUTOMATIC.equals(bizDecisionGeneralEnum);
    }
}
