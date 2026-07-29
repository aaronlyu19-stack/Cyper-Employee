package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum LoanTypeEnum {

    BORROW("BORROW", "借"),
    LOAN("LOAN", "贷"),
    ;
    private String code;

    private String desc;

    LoanTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
