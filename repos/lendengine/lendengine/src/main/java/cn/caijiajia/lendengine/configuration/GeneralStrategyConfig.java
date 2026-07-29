package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.Optional;

/**
 * @author limingliang
 */
@Data
public class GeneralStrategyConfig {

    private Map<BizDecisionGeneralEnum, BizDecisionConfig> configByBizDecision;

    public static Optional<String> fetchSpStrategyKey(GeneralStrategyConfig config, BizDecisionGeneralEnum bizDecisionGeneralEnum) {
        if (config == null) {
            return Optional.empty();
        }
        return config.fetchSpStrategyKey(bizDecisionGeneralEnum);
    }

    public Optional<String> fetchSpStrategyKey(BizDecisionGeneralEnum bizDecisionGeneralEnum) {
        if (configByBizDecision == null) {
            return Optional.empty();
        }
        BizDecisionConfig bizDecisionConfig = configByBizDecision.get(bizDecisionGeneralEnum);
        if (bizDecisionConfig == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(StringUtils.trimToNull(bizDecisionConfig.getSpStrategyKey()));
    }

    @Data
    public static class BizDecisionConfig {

        private String spStrategyKey;
    }
}
