package cn.caijiajia.fundcore.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AdjustLimitStatusEnum {

    APPLYING("01","申请中"),
    SUCCESS("02","成功"),
    FAIL("03","失败"),
    UNKNOWN("00","未知"),

    ;

    private String code;

    private String message;
}
