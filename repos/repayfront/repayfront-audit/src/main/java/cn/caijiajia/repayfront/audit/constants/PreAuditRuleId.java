package cn.caijiajia.repayfront.audit.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预审规则ID枚举
 * 定义所有固定规则的rule_id
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Getter
@AllArgsConstructor
public enum PreAuditRuleId {

    /**
     * 白名单规则
     * 匹配条件：用户在白名单中
     */
    WHITELIST("WHITELIST", "白名单规则"),

    /**
     * 轻资产订单规则
     * 匹配条件：订单为轻资产V2订单
     */
    SEAMLESS_V2("SEAMLESS_V2", "轻资产订单规则"),

    /**
     * 随借随还订单规则
     * 匹配条件：订单为随借随还产品
     */
    ANY_REPAY("ANY_REPAY", "随借随还订单规则"),

    /**
     * 当天审核通过后二次发起规则
     * 匹配条件：当天该订单已审核通过后再次发起
     */
    SAME_DAY_APPROVED("SAME_DAY_APPROVED", "当天审核通过后二次发起规则"),

    /**
     * 指定订单类型规则
     * 匹配条件：订单类型在配置的自动通过列表中
     */
    BUSINESS_TYPE("BUSINESS_TYPE", "指定订单类型规则");

    /**
     * 规则代码
     */
    private final String code;

    /**
     * 规则描述
     */
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static PreAuditRuleId fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PreAuditRuleId ruleId : values()) {
            if (ruleId.getCode().equals(code)) {
                return ruleId;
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