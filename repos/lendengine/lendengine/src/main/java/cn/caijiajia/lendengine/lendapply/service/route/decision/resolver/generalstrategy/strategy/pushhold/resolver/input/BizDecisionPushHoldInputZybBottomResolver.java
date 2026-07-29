package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.api.IBizDecisionPushHoldInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.constants.BizDecisionPushHoldElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.dto.BizDecisionPushHoldReq;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 放款前hold输入项：zyb排期兜底
 *
 * @author 付晓飞
 * @date 2025/9/2 14:03
 */
@Service
public class BizDecisionPushHoldInputZybBottomResolver implements IBizDecisionPushHoldInputResolver {

    @Autowired
    private LcConfigs lcConfigs;

    // zyb 资金包key
    private final static String ZYB_KEY = "ZYB";
    // zyb 资金包兜底金额
    private final static int ZYB_BOTTOM_SCHEDULE_WAN = 5000;

    @Override
    public String resolve(BizDecisionPushHoldReq req) {
        Map<String, String> tcWeNaAssetMapNew = lcConfigs.getTcWeNaAssetMapNew();
        if (tcWeNaAssetMapNew == null || tcWeNaAssetMapNew.isEmpty()) {
            // 资金排期结果为空，返回false
            return "false";
        }
        String zybTc = tcWeNaAssetMapNew.get(ZYB_KEY);
        if (zybTc == null || Integer.parseInt(zybTc) < ZYB_BOTTOM_SCHEDULE_WAN) {
            // zyb 资金包排期没有 或 排期金额小于5000，返回false
            return "false";
        }
        return "true";
    }

    @Override
    public BizDecisionPushHoldElementEnum elementProvided() {
        return BizDecisionPushHoldElementEnum.TC_ZYB_BOTTOM;
    }
}
