package cn.caijiajia.repayfront.audit.dto.preauditpolicy;

import lombok.*;

import java.util.Date;

/**
 * 预审规则信息 DTO（内部使用）
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreAuditPolicyDTO {

    /**
     * 规则ID
     */
    private String ruleId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则类型：FIXED-固定规则，CUSTOM-可配置规则
     */
    private String ruleType;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 规则条件（JSON格式，原始数据）
     */
    private String ruleCondition;

    /**
     * 特征主题域（可配置规则从rule_condition解析，固定规则为null）
     * 支持的值：STG_ORD_NO-订单，UID-用户
     */
    private String featureSubjectDomain;

    /**
     * 特征字段名（可配置规则从rule_condition解析，固定规则为null）
     */
    private String featureName;

    /**
     * 特征key（可配置规则从rule_condition解析，固定规则为null），用于查询特征值
     */
    private String featureKey;

    /**
     * 特征计算规则（可配置规则从rule_condition解析，固定规则为null）
     */
    private String featureCalculationRule;

    /**
     * 特征阈值（可配置规则从rule_condition解析，固定规则为null）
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

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}