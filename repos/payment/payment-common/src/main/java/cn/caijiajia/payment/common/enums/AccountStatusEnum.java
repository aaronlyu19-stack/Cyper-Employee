package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Deprecated
@Getter
public enum AccountStatusEnum {
    NORMAL("0", "正常"),
    CANCEL("1", "销户"),
    ;

    private String code;
    private String desc;

    AccountStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
