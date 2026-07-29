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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 子订单
 * @author zfl
 * @date 2025/5/12 18:55
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_sub_loan")
public class ClsSubLoanEntity extends BaseEntity {
    @Basic
    @Column(name = "sub_bill_no", nullable = false, length = 45)
    private String subBillNo;

    @Basic
    @Column(name = "main_bill_no", nullable = false, length = 45)
    private String mainBillNo;

    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;

    @Basic
    @Column(name = "loan_term", nullable = false)
    private Integer loanTerm;

    @Basic
    @Column(name = "loan_prin", nullable = false)
    private Integer loanPrin;

    @Basic
    @Column(name = "loan_status", nullable = false, length = 1)
    private String loanStatus;

    @Basic
    @Column(name = "paid_out_time")
    private Date paidOutTime;

    @Basic
    @Column(name = "main_guarantee_company", nullable = false, length = 1)
    private String mainGuaranteeCompany;

    @Basic
    @Column(name = "guarantee_company_code", length = 100)
    private String guaranteeCompanyCode;

    @Basic
    @Column(name = "guarantee_rate", nullable = false, precision = 19, scale = 2)
    private BigDecimal guaranteeRate;

    @Basic
    @Column(name = "again_guarantee", nullable = false, length = 1)
    private String againGuarantee;

    @Basic
    @Column(name = "again_guarantee_company", length = 45)
    private String againGuaranteeCompany;

    @Basic
    @Column(name = "bank", length = 45)
    private String bank;

    @Basic
    @Column(name = "asset_id", length = 45)
    private String assetId;

    @Basic
    @Column(name = "fund_cost_int_rate", precision = 12, scale = 8)
    private BigDecimal fundCostIntRate;
    /**
     * 子借据比例
     */
    @Basic
    @Column(name = "contribution_ratio", precision = 12, scale = 8)
    private BigDecimal contributionRatio;
    /**
     * 是否兜底方
     */
    @Basic
    @Column(name = "back_up", nullable = true, length = 1)
    private String backUp;

    /**
     * 计提精度差
     */
    @Basic
    @Column(name = "accting_accuracy_amt", precision = 12, scale = 8)
    private BigDecimal acctingAccuracyAmt;

    @Basic
    @Column(name = "loan_type", nullable = false, length = 50)
    private String loanType;
}
