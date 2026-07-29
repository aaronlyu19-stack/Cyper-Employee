package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * <pre>
 * 客户统计表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/5
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "customer_summary")
public class CustomerSummaryEntity extends BaseEntity {
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "customer_no", nullable = false, length = 64)
    private String customerNo;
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
    @Column(name = "loan_principal", nullable = false)
    private int loanPrincipal;


}
