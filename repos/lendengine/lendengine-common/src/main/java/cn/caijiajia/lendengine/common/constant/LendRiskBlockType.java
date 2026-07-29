package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum LendRiskBlockType {

    PASS("通过"),
    BLOCK("阻断");

    @Getter
    private String caption;

    LendRiskBlockType(String caption) {
        this.caption = caption;
    }

}
