package cn.caijiajia.lendengine.lendapply.service.route.decision.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum BizDecisionRuleEnum {

    /**
     * bizDecisionRuleEnum
     */
    DO_LEND_PREVIOUS("资方放款前"),
    AFTER_RESELECT_BANK("重路由资方后");

    @Getter
    private final String caption;

    BizDecisionRuleEnum(String caption) {

        this.caption = caption;
    }
}
