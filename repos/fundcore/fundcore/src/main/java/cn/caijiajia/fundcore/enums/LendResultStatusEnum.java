package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LendResultStatusEnum {
    HTHC("2209","回退红冲"),
    SUCCESS("2202","放款成功"),
    FAIL("2203","放款失败"),
    UNKNOWN("2201","未知")
    ;
    private String code;

    private String message;
}
