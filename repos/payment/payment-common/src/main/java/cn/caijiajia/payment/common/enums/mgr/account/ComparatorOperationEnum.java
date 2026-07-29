package cn.caijiajia.payment.common.enums.mgr.account;

import lombok.Getter;
import org.apache.commons.collections4.ComparatorUtils;

import java.math.BigDecimal;

@Getter
public enum ComparatorOperationEnum {

    EQUAL("等于", "="),
    GREATER_THAN("大于", ">"),
    LESS_THAN("小于", "<"),
    ;

    ComparatorOperationEnum(String desc, String code) {
        this.code = code;
        this.desc = desc;
    }

    private String code;
    private String desc;

    public static Boolean comparator(ComparatorOperationEnum comparatorOperationEnum, BigDecimal beforeValue, BigDecimal afterValue) {
        switch (comparatorOperationEnum) {
            case EQUAL:
                return beforeValue.compareTo(afterValue) == 0;
            case GREATER_THAN:
                return beforeValue.compareTo(afterValue) > 0;
            case LESS_THAN:
                return beforeValue.compareTo(afterValue) < 0;
            default:
                return null;
        }
    }
}
