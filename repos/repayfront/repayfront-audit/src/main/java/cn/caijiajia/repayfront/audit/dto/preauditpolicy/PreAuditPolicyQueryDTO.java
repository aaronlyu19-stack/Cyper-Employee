package cn.caijiajia.repayfront.audit.dto.preauditpolicy;

import lombok.*;

/**
 * 预审规则查询请求 DTO（内部使用）
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreAuditPolicyQueryDTO {

    /**
     * 规则状态：ONLINE, OFFLINE
     */
    private String status;

    /**
     * 规则类型：FIXED, CUSTOM
     */
    private String ruleType;
}