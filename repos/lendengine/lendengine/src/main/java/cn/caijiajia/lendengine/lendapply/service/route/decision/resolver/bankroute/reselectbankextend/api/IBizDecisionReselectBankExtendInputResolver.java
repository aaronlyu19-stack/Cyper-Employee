package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.ILendApplyBizDecisionInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.dto.BizDecisionReselectBankExtendReq;

/**
 * @author limingliang
 */
public interface IBizDecisionReselectBankExtendInputResolver extends ILendApplyBizDecisionInputResolver<BizDecisionReselectBankExtendReq, String> {

    @Override
    String resolve(BizDecisionReselectBankExtendReq req);

}
