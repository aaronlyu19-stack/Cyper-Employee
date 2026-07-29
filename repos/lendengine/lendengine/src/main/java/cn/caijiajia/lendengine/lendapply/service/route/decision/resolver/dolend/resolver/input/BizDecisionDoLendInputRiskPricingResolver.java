package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户风险定价
 *
 * @author 付晓飞
 * @date 2025/6/12 13:52
 */
@Service
public class BizDecisionDoLendInputRiskPricingResolver implements IBizDecisionDoLendInputResolver {

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        LendApplyCommitInput input = req.getInput();
        return loanCorePricingProxyService.safetyFetchRiskPricing(input.getUid(), input.getProductCd(), input.getStage(), input.getLendSource());
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.RISK_PRICING;
    }
}
