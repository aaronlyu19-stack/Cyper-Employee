package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

@Deprecated
public enum DeductProcessEnum {
    DEDUCT_START("扣款开始"),
    DEDUCT_END("扣款结束"),
    RECODE("入账");
    @Getter
    private String caption;

    DeductProcessEnum(String caption) {
        this.caption = caption;
    }
}
