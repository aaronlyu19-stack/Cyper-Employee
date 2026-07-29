package cn.caijiajia.repayfront.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum UserAccType {

    /**
     * userAccType
     */
    HEAVY_ASSET("重资产"),
    LIGHT_ASSET("轻资产");

    @Getter
    private String caption;

    UserAccType(String caption) {
        this.caption = caption;
    }
}
