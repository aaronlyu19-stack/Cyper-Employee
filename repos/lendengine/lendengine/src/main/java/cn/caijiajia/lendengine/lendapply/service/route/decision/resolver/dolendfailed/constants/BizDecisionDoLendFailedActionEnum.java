package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants;

import cn.caijiajia.lendengine.lendapply.util.valextend.IValueExtend;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum BizDecisionDoLendFailedActionEnum implements IValueExtend {

    /**
     * bizDecisionDoLendFailedActionEnum
     */
    DEFAULT("默认行为"),
    AUDIT("风控审核"),
    ;

    @Getter
    private final String caption;

    BizDecisionDoLendFailedActionEnum(String caption) {
        this.caption = caption;
    }

    @Override
    public String fetchVal() {
        return name();
    }

    @Override
    public String fetchDesc() {
        return caption;
    }
}
