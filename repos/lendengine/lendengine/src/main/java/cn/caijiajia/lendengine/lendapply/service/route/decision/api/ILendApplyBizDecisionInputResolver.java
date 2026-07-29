package cn.caijiajia.lendengine.lendapply.service.route.decision.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.dto.BizDecisionLendApplyReq;

/**
 * @author limingliang
 */
public interface ILendApplyBizDecisionInputResolver<T extends BizDecisionLendApplyReq, R> extends IBizDecisionInputResolver<T, R> {

    @Override
    R resolve(T req);

}
