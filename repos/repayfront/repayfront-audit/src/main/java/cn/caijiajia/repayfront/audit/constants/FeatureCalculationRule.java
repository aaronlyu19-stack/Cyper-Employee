package cn.caijiajia.repayfront.audit.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 特征计算规则枚举
 * 定义可配置规则中特征计算的操作符类型
 *
 * @author repayfront-dev
 * @since 2026-03-04
 */
@Getter
@AllArgsConstructor
public enum FeatureCalculationRule {

    /**
     * 大于
     */
    GREATER_THAN(">", "大于"),

    /**
     * 大于等于
     */
    GREATER_THAN_OR_EQUAL(">=", "大于等于"),

    /**
     * 等于
     */
    EQUAL("==", "等于"),

    /**
     * 小于
     */
    LESS_THAN("<", "小于"),

    /**
     * 小于等于
     */
    LESS_THAN_OR_EQUAL("<=", "小于等于"),

    /**
     * 不等于
     */
    NOT_EQUAL("!=", "不等于");

    /**
     * 操作符代码
     */
    private final String code;

    /**
     * 操作符描述
     */
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static FeatureCalculationRule fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (FeatureCalculationRule rule : values()) {
            if (rule.getCode().equals(code)) {
                return rule;
            }
        }
        return null;
    }

    /**
     * 检查code是否有效
     */
    public static boolean isValid(String code) {
        return fromCode(code) != null;
    }
}