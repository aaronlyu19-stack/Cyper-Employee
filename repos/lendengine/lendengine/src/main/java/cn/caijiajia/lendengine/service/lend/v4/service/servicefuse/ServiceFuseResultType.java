package cn.caijiajia.lendengine.service.lend.v4.service.servicefuse;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum ServiceFuseResultType {

    /**
     * ServiceFuseResultType
     */
    NORMAL("正常"),
    DOWNGRADE("降级"),
    ;

    @Getter
    private final String caption;

    ServiceFuseResultType(String caption) {
        this.caption = caption;
    }

    public static boolean isDowngrade(String serviceFuseResultType) {
        return DOWNGRADE.name().equals(serviceFuseResultType);
    }
}
