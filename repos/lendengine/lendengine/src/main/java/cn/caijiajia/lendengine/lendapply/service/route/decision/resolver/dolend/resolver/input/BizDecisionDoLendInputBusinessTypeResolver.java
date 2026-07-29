package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.springframework.stereotype.Service;

/**
 * 业务类型
 *
 * @author 付晓飞
 * @date 2025/7/18 14:33
 */
@Service
public class BizDecisionDoLendInputBusinessTypeResolver implements IBizDecisionDoLendInputResolver {

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        return req.getLendApplyBo().fetchAccount().getAccountType();
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.BUSINESS_TYPE;
    }
}
