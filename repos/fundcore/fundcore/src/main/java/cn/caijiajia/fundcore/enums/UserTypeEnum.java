package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserTypeEnum {

    NEW_USER("0","新户"),
    OLD_USER("1","老户"),
    ;
    private String code;
    private String message;
}
