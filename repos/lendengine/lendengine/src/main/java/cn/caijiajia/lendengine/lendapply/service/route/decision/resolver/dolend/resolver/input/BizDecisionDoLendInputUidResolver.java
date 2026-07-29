package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.springframework.stereotype.Service;

/**
 * @author handian
 * @Date 2022/4/26 17:16
 * @Description:
 */
@Service
public class BizDecisionDoLendInputUidResolver implements IBizDecisionDoLendInputResolver {
    @Override
    public String resolve(BizDecisionDoLendReq req) {
        return req.getInput().getUid();
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.UID;
    }
}
