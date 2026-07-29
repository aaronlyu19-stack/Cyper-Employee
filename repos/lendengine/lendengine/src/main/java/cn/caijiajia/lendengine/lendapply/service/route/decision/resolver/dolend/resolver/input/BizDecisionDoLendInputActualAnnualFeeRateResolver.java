package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionDoLendInputActualAnnualFeeRateResolver implements IBizDecisionDoLendInputResolver {

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        return req.getLendApplyBo().fetchLendRecordDataBo().getActualAnnualFeeRate();
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.ACTUAL_ANNUAL_FEE_RATE;
    }
}
