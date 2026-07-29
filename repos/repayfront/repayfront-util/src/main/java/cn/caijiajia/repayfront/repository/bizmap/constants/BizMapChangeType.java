package cn.caijiajia.repayfront.repository.bizmap.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 白名单变更类型枚举
 *
 * @author repayfront-dev
 * @date 2026-03-16
 */
@Getter
@AllArgsConstructor
public enum BizMapChangeType {

    /**
     * 新增白名单
     */
    ADD("ADD", "新增白名单"),

    /**
     * 重新激活白名单（从失效状态恢复）
     */
    REACTIVATE("REACTIVATE", "重新激活白名单"),

    /**
     * 失效白名单
     */
    EXPIRE("EXPIRE", "失效白名单");

    /**
     * 变更类型代码
     */
    private final String code;

    /**
     * 变更类型描述
     */
    private final String description;

    /**
     * 根据 code 获取枚举
     *
     * @param code 变更类型代码
     * @return 对应的枚举值，如果不存在返回 null
     */
    public static BizMapChangeType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (BizMapChangeType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 验证 code 是否有效
     *
     * @param code 变更类型代码
     * @return true 表示有效
     */
    public static boolean isValid(String code) {
        return fromCode(code) != null;
    }
}