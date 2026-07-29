package cn.caijiajia.repayfront.audit.dto.preauditpolicy;

import lombok.*;

import java.util.List;

/**
 * 预审规则批量更新请求 DTO（内部使用）
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreAuditPolicyBatchUpdateDTO {

    /**
     * 规则列表
     */
    private List<PreAuditPolicyRuleInfo> rules;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 预审规则信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PreAuditPolicyRuleInfo {

        /**
         * 规则ID
         */
        private String ruleId;

        /**
         * 规则名称
         */
        private String ruleName;

        /**
         * 优先级
         */
        private Integer priority;

        /**
         * 特征主题域
         * 支持的值：STG_ORD_NO-订单，UID-用户
         */
        private String featureSubjectDomain;

        /**
         * 特征字段名
         */
        private String featureName;

        /**
         * 特征key，用于查询特征值
         */
        private String featureKey;

        /**
         * 特征计算规则
         */
        private String featureCalculationRule;

        /**
         * 特征阈值
         */
        private String featureThreshold;

        /**
         * 规则状态：ONLINE-上线，OFFLINE-下线
         */
        private String status;

        /**
         * 规则描述
         */
        private String description;
    }
}