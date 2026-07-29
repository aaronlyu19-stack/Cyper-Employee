package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AccountStatusEnum {

    NORMAL("0","正常"),
    TEMPORARY_FREEZE("1","临时冻结"),
    PERMANENT_FREEZE("2","永久冻结"),
    CLOSE("3","注销"),
    LOCK("4","止付")

    ;


    private String code;

    private String message;

    public static AccountStatusEnum accountStatus2Enum(String accountStatus) {
        for (AccountStatusEnum accountStatusEnum : AccountStatusEnum.values()) {
            if (accountStatusEnum.name().equals(accountStatus)) {
                return accountStatusEnum;
            }
        }
        return null;
    }

    public static AccountStatusEnum accountCode2Enum(String code) {
        for (AccountStatusEnum accountStatusEnum : AccountStatusEnum.values()) {
            if (accountStatusEnum.getCode().equals(code)) {
                return accountStatusEnum;
            }
        }
        return null;
    }
}
