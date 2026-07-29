package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author LiLinZhi
 * @desc 计费规则枚举类
 * @date 2019-03-20 6:07 PM
 */
@Getter
@AllArgsConstructor
public enum ExtraFeeMethodEnum {


    ZERO("ZERO", "零附加费法"),
    EQUAL_PRINCIPAL_AND_FEE("EQUAL_PRINCIPAL_AND_FEE", "等额本息法"),
    FEE_RATE_PRINCIPAL("FEE_RATE_PRINCIPAL", "费率本金法"),
    FEE_RATE_PRINCIPAL_FEE("FEE_RATE_PRINCIPAL_FEE", "费率本息法"),

    INTEREST_RATE_RATIO("INTEREST_RATE_RATIO", "利率占比法"),
    DIVIDE_RATIO("DIVIDE_RATIO", "分成比例法");


    private String code;

    private String value;
    /**
     * code->Enum
     */
    public static ExtraFeeMethodEnum fromCode(final String code) {
        for (ExtraFeeMethodEnum each : ExtraFeeMethodEnum.values()) {
            if (each.code.equals(code)) {
                return each;
            }
        }
        return null;
    }
    /**
     * value-Enum
     */
    public static ExtraFeeMethodEnum fromValue(final String value) {
        for (ExtraFeeMethodEnum each : ExtraFeeMethodEnum.values()) {
            if (each.value.equals(value)) {
                return each;
            }
        }

        return null;
    }
}
