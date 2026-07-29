package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum BizDecisionDoLendFailedElementEnum implements IElementProvided {

    /**
     * input
     */
    BANK("decision_req_bank", "失败资方列表"),
    UID("decision_req_uid", "用户uid"),

    /**
     * output
     */
    OUTPUT("OUTPUT", "输出"),
    DO_LEND_FAILED_ACTION("decisionResult", "放款失败后操作"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BizDecisionDoLendFailedElementEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
