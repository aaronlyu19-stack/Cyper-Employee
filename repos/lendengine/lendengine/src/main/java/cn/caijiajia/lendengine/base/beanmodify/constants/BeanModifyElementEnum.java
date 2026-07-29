package cn.caijiajia.lendengine.base.beanmodify.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum BeanModifyElementEnum implements IElementProvided {

    /**
     * input
     */
    RETRY_TEMPLATE("retryTemplate", "消息重试策略"),

    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BeanModifyElementEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
