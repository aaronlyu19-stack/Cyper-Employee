package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.api.IBizDecisionDoLendFailedInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.dto.BizDecisionDoLendFailedReq;
import org.springframework.stereotype.Service;

/**
 * 重路由之后走风险策略输入参数拼装
 *
 * @author limingliang
 */
@Service
public class BizDecisionDoLendFailedInputUidResolver implements IBizDecisionDoLendFailedInputResolver {

    @Override
    public String resolve(BizDecisionDoLendFailedReq req) {
        return req.getInput().getUid();
    }

    @Override
    public BizDecisionDoLendFailedElementEnum elementProvided() {
        return BizDecisionDoLendFailedElementEnum.UID;
    }
}
