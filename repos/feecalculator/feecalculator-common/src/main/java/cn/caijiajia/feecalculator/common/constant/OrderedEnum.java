package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.beans.ConstructorProperties;

/**
 * @author lujie
 * @desc 顺序枚举
 * @date 2019-04-15 17:49:16
 */
@Getter
@AllArgsConstructor
public enum OrderedEnum {
    FIRST("First", "第一次"),
    SECOND("Second", "第二次"),
    NON_FIRST("NonFirst", "非第一次"),
    LAST("Last", "最后一次"),
    UNCHECK("UnCheck", "不检查");

    private String code;

    private String value;

    /**
     * code-Enum
     */
    public static OrderedEnum fromCode(final String code) {
        for (OrderedEnum each : OrderedEnum.values()) {
            if (each.code.equals(code)) {
                return each;
            }
        }

        return OrderedEnum.UNCHECK;
    }

    /**
     * value-Enum
     */
    public static OrderedEnum fromValue(final String value) {
        for (OrderedEnum each : OrderedEnum.values()) {
            if (each.value.equals(value)) {
                return each;
            }
        }
        return OrderedEnum.UNCHECK;
    }
}
