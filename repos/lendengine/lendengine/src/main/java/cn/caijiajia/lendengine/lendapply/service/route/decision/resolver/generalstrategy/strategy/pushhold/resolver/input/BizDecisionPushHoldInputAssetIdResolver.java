package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.api.IBizDecisionPushHoldInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.constants.BizDecisionPushHoldElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.dto.BizDecisionPushHoldReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 放款前hold输入项：assetid
 *
 * @author 付晓飞
 * @date 2025/9/2 13:56
 */
@Service
public class BizDecisionPushHoldInputAssetIdResolver implements IBizDecisionPushHoldInputResolver {

    @Override
    public String resolve(BizDecisionPushHoldReq req) {
        return Objects.requireNonNull(StringUtils.trimToNull(req.getContext().getLendApplyBo().fetchLendRecordDataBo().getAssetId()), "assetId 不能为空");
    }

    @Override
    public BizDecisionPushHoldElementEnum elementProvided() {
        return BizDecisionPushHoldElementEnum.ASSET_ID;
    }
}
