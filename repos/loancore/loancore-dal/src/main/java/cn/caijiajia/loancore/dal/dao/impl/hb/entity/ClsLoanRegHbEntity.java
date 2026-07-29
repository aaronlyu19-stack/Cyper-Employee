package cn.caijiajia.loancore.dal.dao.impl.hb.entity;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanRegEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.*;
import java.sql.Timestamp;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Entity
@Table(name = "cls_loan_reg")
@Getter
@Setter
@ToString
public class ClsLoanRegHbEntity extends ClsLoanRegEntity {

    @Basic
    @Column(name = "product_group_cd", nullable = false, length = 32)
    private String productGroupCd;
    @Basic
    @Column(name = "product_sub_cd", nullable = false, length = 80)
    private String productSubCd;
    @Basic
    @Column(name = "is_need_audit", nullable = false, length = 1)
    private String isNeedAudit;
    @Basic
    @Column(name = "audit_user_id", nullable = true, length = 32)
    private String auditUserId;
    @Basic
    @Column(name = "audit_user_name", nullable = true, length = 64)
    private String auditUserName;
    @Basic
    @Column(name = "audit_time", nullable = true)
    private Timestamp auditTime;
    @Basic
    @Column(name = "audit_result", nullable = true, length = 1)
    private String auditResult;
    @Basic
    @Column(name = "audit_memo", nullable = true, length = 400)
    private String auditMemo;
    @Basic
    @Column(name = "opt_user_id", nullable = true, length = 32)
    private String optUserId;
    @Basic
    @Column(name = "opt_user_name", nullable = true, length = 64)
    private String optUserName;
    @Basic
    @Column(name = "opt_time", nullable = true)
    private Timestamp optTime;
    @Basic
    @Column(name = "opt_reason", nullable = true, length = 32)
    private String optReason;
    @Basic
    @Column(name = "opt_memo", nullable = true, length = 400)
    private String optMemo;

}
