package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 资方是否支持权益放款
 *
 * @author 付晓飞
 * @date 2025/6/12 13:52
 */
@Service
public class BizDecisionDoLendInputAssetSupportBenefitsResolver implements IBizDecisionDoLendInputResolver {

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        String assetId = req.getLendApplyBo().fetchLendRecordDataBo().getAssetId();
        String bank = req.getLendApplyBo().fetchLendRecordDataBo().getBank();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, assetId);
        boolean supportBenefits = lendConfig != null && BooleanUtils.isTrue(lendConfig.getLendSparklingModule().getSupportBenefits());
        return BooleanUtils.toStringTrueFalse(supportBenefits);
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.ASSET_SUPPORT_BENEFITS;
    }
}
