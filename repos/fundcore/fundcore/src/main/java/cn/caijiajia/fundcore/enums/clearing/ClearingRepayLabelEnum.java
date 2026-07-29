package cn.caijiajia.fundcore.enums.clearing;

import cn.caijiajia.fundrecon.enums.RepayActualType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @author MJC
 * @create 2021/9/8
 * @desc 二清 还款标记
 **/
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ClearingRepayLabelEnum {

    BENEFIT("benefit", "分润"),
    COMPENSATORY("compensatory", "代偿"),
    BUYBACK("buyback", "回购"),
    CLAIM("claim", "理赔"),
    REPAY_PLAN("REPAY_PLAN", "还款计划");

    private String code;

    private String desc;

    public static ClearingRepayLabelEnum code2Enum(String code) {
        if (StringUtils.isEmpty(code)) {
            return null;
        }
        for (ClearingRepayLabelEnum repayLabelEnum : ClearingRepayLabelEnum.values()) {
            if (repayLabelEnum.code.equals(code)) {
                return repayLabelEnum;
            }
        }
        return null;
    }

    public static ClearingRepayLabelEnum name2Enum(String name) {
        if (StringUtils.isEmpty(name)) {
            return null;
        }
        for (ClearingRepayLabelEnum repayLabelEnum : ClearingRepayLabelEnum.values()) {
            if (repayLabelEnum.name().equals(name)) {
                return repayLabelEnum;
            }
        }
        return null;
    }

    public static ClearingRepayLabelEnum actualType2Enum(String actualType) {
        if (StringUtils.isEmpty(actualType)) {
            return null;
        }
        if (RepayActualType.BENEFIT.name().equals(actualType)) {
            return BENEFIT;
        }
        if (RepayActualType.COMPENSATORY.name().equals(actualType)) {
            return COMPENSATORY;
        }
        if (RepayActualType.BUYBACK.name().equals(actualType)) {
            return BUYBACK;
        }
        return null;
    }

    public static String code2code(String code) {
        if (StringUtils.isEmpty(code)) {
            return null;
        }
        for (ClearingRepayLabelEnum repayLabelEnum : ClearingRepayLabelEnum.values()) {
            if (repayLabelEnum.code.equals(code)) {
                return repayLabelEnum.getCode();
            }
        }
        return null;
    }
}
