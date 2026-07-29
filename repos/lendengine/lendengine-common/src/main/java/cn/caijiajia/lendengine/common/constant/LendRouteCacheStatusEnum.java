package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * @author limingliang
 */

public enum LendRouteCacheStatusEnum {

    /**
     * 缓存启用且缓存有效
     */
    VALID("缓存正常"),

    /**
     * 需要更新缓存
     */
    INVALID("缓存失效"),

    /**
     * 不能使用缓存
     */
    DISABLED("缓存禁用"),
    ;

    @Getter
    private final String caption;

    LendRouteCacheStatusEnum(String caption) {
        this.caption = caption;
    }


}
