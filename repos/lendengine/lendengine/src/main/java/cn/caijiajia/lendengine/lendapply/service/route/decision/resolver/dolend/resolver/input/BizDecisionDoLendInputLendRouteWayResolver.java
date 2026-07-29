package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

/**
 * 借款路由类型
 *
 * @author 付晓飞
 * @date 2025/7/18 14:33
 */
@Service
public class BizDecisionDoLendInputLendRouteWayResolver implements IBizDecisionDoLendInputResolver {

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        // 如果失败资方是空，则为首次借款，否则为轮询
        boolean empty = CollectionUtils.isEmpty(req.getLendApplyBo().fetchBankRoute().getLendFailedBankList());
        return empty ? LendRouteWayEnum.OUT_ST.name() : LendRouteWayEnum.POLL.name();
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.LEND_ROUTE_WAY;
    }
}
