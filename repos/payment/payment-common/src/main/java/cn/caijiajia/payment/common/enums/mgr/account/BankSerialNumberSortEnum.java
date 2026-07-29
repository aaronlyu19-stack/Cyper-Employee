package cn.caijiajia.payment.common.enums.mgr.account;

import lombok.Getter;

@Getter
public enum BankSerialNumberSortEnum {

    ASC("升序"),
    DESC("降序"),
    ;

    private String desc;

    BankSerialNumberSortEnum(String desc) {
        this.desc = desc;
    }

}
