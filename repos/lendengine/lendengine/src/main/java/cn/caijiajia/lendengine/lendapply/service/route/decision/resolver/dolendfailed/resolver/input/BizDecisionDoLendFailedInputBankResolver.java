package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.api.IBizDecisionDoLendFailedInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.dto.BizDecisionDoLendFailedReq;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.SelectBankUtils;
import cn.caijiajia.lendengine.lendapply.util.ValueAnalysisUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionDoLendFailedInputBankResolver implements IBizDecisionDoLendFailedInputResolver {

    @Override
    public String resolve(BizDecisionDoLendFailedReq req) {
        return ValueAnalysisUtils.warnForEmpty(StringUtils.trimToEmpty(
                SelectBankUtils.lendFailedBankListStrV3(req.getFailedBankList())
        ), "failedBankList");
    }

    @Override
    public BizDecisionDoLendFailedElementEnum elementProvided() {
        return BizDecisionDoLendFailedElementEnum.BANK;
    }
}
