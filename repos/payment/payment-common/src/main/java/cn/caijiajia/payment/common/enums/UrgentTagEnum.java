package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum UrgentTagEnum {
    ORDINARY("ORDINARY", "普通"),
    URGENT("URGENT", "加急"),
    EXTRA_URGENT("EXTRA_URGENT", "特急"),
    ;

    private String code;

    private String desc;

    UrgentTagEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
