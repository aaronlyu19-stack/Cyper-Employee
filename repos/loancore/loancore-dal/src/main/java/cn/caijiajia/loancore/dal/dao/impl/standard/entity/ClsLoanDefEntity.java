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

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_loan_def")
public class ClsLoanDefEntity extends BaseEntity {
    @Basic
    @Column(name = "org", nullable = false, length = 12)
    private String org;
    @Basic
    @Column(name = "ex_biz_order_id", nullable = false, length = 64)
    private String exBizOrderId;
    @Basic
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;
    @Basic
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;
    @Basic
    @Column(name = "product_sub_cd", nullable = false, length = 80)
    private String productSubCd;
    @Basic
    @Column(name = "loan_term", nullable = false)
    private int loanTerm;
    @Basic
    @Column(name = "cycle_interval", nullable = false)
    private int cycleInterval;
    @Basic
    @Column(name = "withdraw_amt", nullable = false, precision = 0)
    private int withdrawAmt;
    @Basic
    @Column(name = "repay_method", nullable = false, length = 2)
    private String repayMethod;
    @Basic
    @Column(name = "int_rate_period", nullable = false, length = 1)
    private String intRatePeriod;
    @Basic
    @Column(name = "int_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal intRate;
    @Basic
    @Column(name = "pen_radix", nullable = false, length = 20)
    private String penRadix;
    @Basic
    @Column(name = "pen_rate_period", nullable = false, length = 1)
    private String penRatePeriod;
    @Basic
    @Column(name = "pen_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal penRate;
    @Basic
    @Column(name = "comp_rate_period", nullable = true, length = 1)
    private String compRatePeriod;
    @Basic
    @Column(name = "comp_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal compRate;
    @Basic
    @Column(name = "is_joint_loan", nullable = false, length = 1)
    private String isJointLoan;
    @Basic
    @Column(name = "purpose", nullable = true, length = 8)
    private String purpose;
    @Basic
    @Column(name = "risk_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal riskIntRate;
    @Basic
    @Column(name = "fund_cost_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal fundCostIntRate;

}
