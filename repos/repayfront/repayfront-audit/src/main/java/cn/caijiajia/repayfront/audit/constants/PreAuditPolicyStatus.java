package cn.caijiajia.repayfront.audit.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预审规则状态枚举
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Getter
@AllArgsConstructor
public enum PreAuditPolicyStatus {

    /**
     * 上线
     */
    ONLINE("ONLINE", "上线"),

    /**
     * 下线
     */
    OFFLINE("OFFLINE", "下线");

    /**
     * 状态码
     */
    private final String code;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static PreAuditPolicyStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PreAuditPolicyStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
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