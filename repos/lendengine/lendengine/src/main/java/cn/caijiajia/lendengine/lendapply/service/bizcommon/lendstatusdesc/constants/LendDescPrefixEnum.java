package cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum LendDescPrefixEnum {

    /**
     * lendStatusDescPrefixEnum
     */
    SYSTEM("LE"),
    BG("BG"),
    RPC("RPC"),
    AUDIT_AFTER_DOCKING_FAILED("二次风控"),
    ;

    @Getter
    private final String prefix;

    @Getter
    private final String caption;

    LendDescPrefixEnum(String prefix) {
        this(prefix, null);
    }

    LendDescPrefixEnum(String prefix, String caption) {
        this.prefix = prefix;
        this.caption = caption;
    }

}
