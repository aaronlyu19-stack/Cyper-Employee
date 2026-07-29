package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.springframework.stereotype.Service;

/**
 * 曝光权益类型
 *
 * @author 付晓飞
 * @date 2025/12/11 16:42
 */
@Service
public class BizDecisionDoLendInputExposeEquityProductClassResolver implements IBizDecisionDoLendInputResolver {

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        return req.getLendApplyBo().fetchEquityInfo().getExposeEquityProductClass();
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.EXPOSE_EQUITY_PRODUCT_CLASS;
    }
}
