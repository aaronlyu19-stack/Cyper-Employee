package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.resolver.input;

import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.api.IBizDecisionPushHoldInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.constants.BizDecisionPushHoldElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.dto.BizDecisionPushHoldReq;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

/**
 * 放款前hold输入项：是否轮询
 *
 * @author 付晓飞
 * @date 2025/9/2 14:03
 */
@Service
public class BizDecisionPushHoldInputLendRouteWayResolver implements IBizDecisionPushHoldInputResolver {

    @Override
    public String resolve(BizDecisionPushHoldReq req) {
        // 如果是轮询的资方，则返回轮询
        boolean reselectBank = BooleanUtils.isTrue(req.getContext().getLendApplyBo().fetchLendRecordDataBo().getReselectBank());
        return reselectBank ? LendRouteWayEnum.POLL.name() : LendRouteWayEnum.OUT_ST.name();
    }

    @Override
    public BizDecisionPushHoldElementEnum elementProvided() {
        return BizDecisionPushHoldElementEnum.LEND_ROUTE_WAY;
    }
}
