package cn.caijiajia.repayfront.mysql.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 预审规则表实体类
 * 对应数据库表：pre_audit_policy
 * 使用 dal-jdbc-mybatis-plus 通用 DAO
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "pre_audit_policy")
public class TPreAuditPolicy {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 规则ID（唯一标识）
     */
    @Column(name = "rule_id")
    private String ruleId;

    /**
     * 规则名称
     */
    @Column(name = "rule_name")
    private String ruleName;

    /**
     * 规则类型：FIXED-固定规则，CUSTOM-可配置规则
     */
    @Column(name = "rule_type")
    private String ruleType;

    /**
     * 优先级（数字越小优先级越高）：固定规则1-10，可配置规则11-100
     */
    @Column(name = "priority")
    private Integer priority;

    /**
     * 规则条件（JSON格式）
     */
    @Column(name = "rule_condition")
    private String ruleCondition;

    /**
     * 规则状态：ONLINE-上线，OFFLINE-下线
     */
    @Column(name = "status")
    private String status;

    /**
     * 规则描述
     */
    @Column(name = "description")
    private String description;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by")
    private String updatedBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private Date updatedAt;
}