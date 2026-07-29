package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor
public enum FirstLoanTagEnum {

    FIRST_LOAN("0", "首借"),
    NOT_FIRST_LOAN("1", "复借"),
    ;

    private String code;

    private String message;

    public static FirstLoanTagEnum getFirstLoanEnum(String code) {
        for (FirstLoanTagEnum value : FirstLoanTagEnum.values()) {
            if (Objects.equals(code, value.getCode())) {
                return value;
            }
        }
        return null;
    }
}
