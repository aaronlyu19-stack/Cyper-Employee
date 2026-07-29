package cn.caijiajia.repayfront.audit.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 特征主题域枚举
 * 定义特征查询的主题域类型
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Getter
@AllArgsConstructor
public enum FeatureSubjectDomain {

    /**
     * 用户主题域
     * 标识符为用户ID（uid）
     */
    UID("UID", "用户主题域"),

    /**
     * 订单主题域
     * 标识符为订单号（repayElementNo）
     */
    STG_ORD_NO("STG_ORD_NO", "订单主题域");

    /**
     * 主题域代码
     */
    private final String code;

    /**
     * 主题域描述
     */
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static FeatureSubjectDomain fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (FeatureSubjectDomain domain : values()) {
            if (domain.getCode().equals(code)) {
                return domain;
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