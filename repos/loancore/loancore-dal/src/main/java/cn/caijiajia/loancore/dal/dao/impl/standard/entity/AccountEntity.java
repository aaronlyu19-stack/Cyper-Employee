package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

/**
 * <pre>
 * 信贷账户表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/2
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "account")
public class AccountEntity extends BaseEntity {
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "customer_no", nullable = false, length = 64)
    private String customerNo;
    @Basic
    @Column(name = "account_id", nullable = false, length = 36)
    private String accountId;
    @Basic
    @Column(name = "account_no", nullable = false, length = 40)
    private String accountNo;
    @Basic
    @Column(name = "account_status", nullable = false, length = 20)
    private String accountStatus;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "open_date", nullable = false)
    private Date openDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "expire_date", nullable = true)
    private Date expireDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "frozen_date", nullable = true)
    private Date frozenDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "unfrozen_date", nullable = true)
    private Date unfrozenDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "cancellation_date", nullable = true)
    private Date cancellationDate;
    @Basic
    @Column(name = "overdue_stage", nullable = false, length = 10)
    private String overdueStage;
    @Basic
    @Column(name = "hst_max_overdue_stage", nullable = false, length = 10)
    private String hstMaxOverdueStage;
    @Basic
    @Column(name = "overdue_days", nullable = false)
    private int overdueDays;
    @Basic
    @Column(name = "hst_max_overdue_days", nullable = false)
    private int hstMaxOverdueDays;
    @Basic
    @Column(name = "stmt_day", nullable = true)
    private Integer stmtDay;
    @Basic
    @Column(name = "pmt_day", nullable = true)
    private Integer pmtDay;
    @Basic
    @Column(name = "default_term", nullable = true)
    private Integer defaultTerm;
    @Basic
    @Column(name = "loan_principal", nullable = false)
    private int loanPrincipal;
}
