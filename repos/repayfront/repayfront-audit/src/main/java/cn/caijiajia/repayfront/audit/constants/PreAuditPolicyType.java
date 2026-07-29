package cn.caijiajia.repayfront.audit.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预审规则类型枚举
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Getter
@AllArgsConstructor
public enum PreAuditPolicyType {

    /**
     * 固定规则
     */
    FIXED("FIXED", "固定规则"),

    /**
     * 可配置规则
     */
    CUSTOM("CUSTOM", "可配置规则");

    /**
     * 类型码
     */
    private final String code;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static PreAuditPolicyType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PreAuditPolicyType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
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