package cn.caijiajia.repayfront.audit.dto.repay.output;

import cn.caijiajia.repayfront.audit.constants.PreAuditRuleId;
import lombok.*;

/**
 * 预审结果DTO
 * 包含预审状态和命中的规则ID
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreAuditResult {

    /**
     * 预审状态
     */
    private RepayElementPreSubmitOutput.PreSubmitStatus status;

    /**
     * 命中的规则ID
     * 如果是固定规则，值为PreAuditRuleId枚举的code（如WHITELIST、SEAMLESS_V2等）
     * 如果是可配置规则，值为pre_audit_policy表中的rule_id
     * 如果未命中任何规则（默认逻辑），值为null
     */
    private String ruleId;

    /**
     * 规则描述（可选，用于日志记录）
     */
    private String ruleDescription;

    /**
     * 创建自动通过的结果
     */
    public static PreAuditResult autoPass(String ruleId, String ruleDescription) {
        return PreAuditResult.builder()
            .status(RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS)
            .ruleId(ruleId)
            .ruleDescription(ruleDescription)
            .build();
    }

    /**
     * 创建需要人工审核的结果
     */
    public static PreAuditResult manualAudit() {
        return PreAuditResult.builder()
            .status(RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT)
            .ruleId(null)
            .ruleDescription("默认逻辑：需要人工审核")
            .build();
    }

    /**
     * 创建超过次数限制的结果
     */
    public static PreAuditResult exceedLimit() {
        return PreAuditResult.builder()
            .status(RepayElementPreSubmitOutput.PreSubmitStatus.EXCEED_LIMIT)
            .ruleId(null)
            .ruleDescription("超过当天审核次数限制")
            .build();
    }

    /**
     * 创建审核中的结果
     */
    public static PreAuditResult auditing() {
        return PreAuditResult.builder()
            .status(RepayElementPreSubmitOutput.PreSubmitStatus.AUDITING)
            .ruleId(null)
            .ruleDescription("审核中")
            .build();
    }
}