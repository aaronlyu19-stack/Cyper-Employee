package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.api.IBizDecisionReselectBankExtendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.dto.BizDecisionReselectBankExtendReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author handian
 * @Date 2022/5/10 16:44
 * @Description:
 */
@Service
@Slf4j
public class BizDecisionReselectBankExtendInputApplyPrincipalResolver implements IBizDecisionReselectBankExtendInputResolver {

    @Override
    public String resolve(BizDecisionReselectBankExtendReq req) {
        Integer applyPrincipal = req.getLendApplyBo().fetchAmount().getApplyPrincipal();
        if (applyPrincipal == null) {
            applyPrincipal = req.getInput().getLendAmount();
        }
        return String.valueOf(applyPrincipal);
    }

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionBankRouteElementEnum.APPLY_PRINCIPAL;
    }
}
