package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

/**
 * 是否使用权益
 *
 * @author 付晓飞
 * @date 2025/6/12 13:50
 */
@Service
public class BizDecisionDoLendInputHasUsedEquityResolver implements IBizDecisionDoLendInputResolver {

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        return BooleanUtils.toStringTrueFalse(req.getLendApplyBo().fetchEquityInfo().isHasUsedEquity());
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.HAS_USED_EQUITY;
    }
}
