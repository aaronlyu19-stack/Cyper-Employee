package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author handian
 * @Date 2022/8/19 14:04
 * @Description:
 */
@AllArgsConstructor
public enum BizDecisionHoldFuseAutomicElementEnum implements IElementProvided {
    /**
     * input
     */
    METRIC_LABEL("metric_label", "指标数据"),

    /**
     * output
     */
    DECISION_RESULT("isHanding", "是否执行结果"),
    BANK_INFO_LIST("handingActionList", "资方信息"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;


}
