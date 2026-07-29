package cn.caijiajia.repayfront.mysql.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 预审记录表实体类
 * 对应数据库表：pre_audit_record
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
@Table(name = "pre_audit_record")
public class TPreAuditRecord {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 业务流水号（全链路追踪，由前端生成并传递，可为空）
     */
    @Column(name = "repay_flow_id")
    private String repayFlowId;

    /**
     * 业务流水号
     */
    @Column(name = "biz_serial")
    private String bizSerial;

    /**
     * 用户ID
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 还款要素编号
     */
    @Column(name = "repay_element_no")
    private String repayElementNo;

    /**
     * 还款金额
     */
    @Column(name = "repay_amount")
    private BigDecimal repayAmount;

    /**
     * 还款分类：STAGE-分期，BILL-账单
     */
    @Column(name = "repay_category")
    private String repayCategory;

    /**
     * 策略编码（匹配的规则ID）
     */
    @Column(name = "policy_code")
    private String policyCode;

    /**
     * 审核状态：AUTO_PASS-自动通过，MANUAL_AUDIT-需要人工审核，EXCEED_LIMIT-超过次数限制
     */
    @Column(name = "audit_status")
    private String auditStatus;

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