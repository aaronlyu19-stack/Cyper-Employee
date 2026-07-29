package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.ILendApplyBizDecisionInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;

/**
 * @author limingliang
 */
public interface IBizDecisionDoLendInputResolver extends ILendApplyBizDecisionInputResolver<BizDecisionDoLendReq, String> {

    @Override
    String resolve(BizDecisionDoLendReq req);

}
