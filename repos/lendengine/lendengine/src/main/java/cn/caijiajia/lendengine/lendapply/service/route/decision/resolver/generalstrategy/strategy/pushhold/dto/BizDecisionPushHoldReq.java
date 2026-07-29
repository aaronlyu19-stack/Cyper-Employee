package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.dto;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IGeneralStrategyParamReq;
import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Getter
@Setter
public class BizDecisionPushHoldReq implements IGeneralStrategyParamReq {

    private LendApplyCommitContext context;

    public static BizDecisionPushHoldReq of(LendApplyCommitContext context) {
        BizDecisionPushHoldReq req = new BizDecisionPushHoldReq();
        req.setContext(context);
        return req;
    }
}
