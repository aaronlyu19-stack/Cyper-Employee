package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionDoLendInputApplyPrincipleResolver implements IBizDecisionDoLendInputResolver {

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        return String.valueOf(BizFlowFieldGetter.applyPrincipal(req.getInput(), req.getLendApplyBo()));
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.APPLY_PRINCIPLE;
    }
}
