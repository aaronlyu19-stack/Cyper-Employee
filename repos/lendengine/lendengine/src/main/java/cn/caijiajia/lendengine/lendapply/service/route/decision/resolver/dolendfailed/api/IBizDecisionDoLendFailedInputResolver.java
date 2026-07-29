package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.ILendApplyBizDecisionInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.dto.BizDecisionDoLendFailedReq;

/**
 * @author limingliang
 */
public interface IBizDecisionDoLendFailedInputResolver extends ILendApplyBizDecisionInputResolver<BizDecisionDoLendFailedReq, String> {

    @Override
    String resolve(BizDecisionDoLendFailedReq req);

}
