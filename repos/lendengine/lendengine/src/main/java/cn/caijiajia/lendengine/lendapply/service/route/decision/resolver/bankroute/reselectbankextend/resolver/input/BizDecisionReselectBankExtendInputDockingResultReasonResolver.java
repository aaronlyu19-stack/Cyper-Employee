package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.api.IBizDecisionReselectBankExtendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.dto.BizDecisionReselectBankExtendReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionReselectBankExtendInputDockingResultReasonResolver implements IBizDecisionReselectBankExtendInputResolver {

    @Override
    public String resolve(BizDecisionReselectBankExtendReq req) {
        String reason = req.getLendApplyBo().fetchLendRecordDataBo().fetchDockingResult().getRawReason();
        return StringUtils.trimToEmpty(reason);
    }

    @Override
    public BizDecisionBankRouteElementEnum elementProvided() {
        return BizDecisionBankRouteElementEnum.DOCKING_RESULT_REASON;
    }
}
