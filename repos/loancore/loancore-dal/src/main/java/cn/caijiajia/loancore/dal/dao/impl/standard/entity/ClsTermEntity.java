package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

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
@Table(name = "cls_term")
public class ClsTermEntity extends BaseEntity {
    @Basic
    @Column(name = "term_id", nullable = false, length = 45)
    private String termId;
    @Basic
    @Column(name = "org", nullable = false, length = 12)
    private String org;
    @Basic
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;
    @Basic
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;
    @Basic
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "stmt_no", nullable = true, length = 6)
    private String stmtNo;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;
    @Basic
    @Column(name = "product_sub_cd", nullable = true, length = 80)
    private String productSubCd;
    @Basic
    @Column(name = "term_no", nullable = false)
    private int termNo;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "pmt_due_date", nullable = false)
    private Date pmtDueDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "grace_date", nullable = false)
    private Date graceDate;
    @Basic
    @Column(name = "term_status", nullable = false, length = 1)
    private String termStatus;
    @Basic
    @Column(name = "age_cd", nullable = false, length = 1)
    private String ageCd;
    @Basic
    @Column(name = "due_bal", nullable = false, precision = 0)
    private int dueBal;
    @Basic
    @Column(name = "orig_schd_prin", nullable = false, precision = 0)
    private int origSchdPrin;
    @Basic
    @Column(name = "orig_schd_int", nullable = false, precision = 0)
    private int origSchdInt;
    @Basic
    @Column(name = "orig_schd_guar_fee", nullable = false, precision = 0)
    private int origSchdGuarFee;
    @Basic
    @Column(name = "orig_schd_pen", nullable = true, precision = 0)
    private Integer origSchdPen;
    @Basic
    @Column(name = "orig_schd_pre_fee", nullable = true, precision = 0)
    private Integer origSchdPreFee;
    @Basic
    @Column(name = "orig_schd_comp", nullable = true, precision = 0)
    private Integer origSchdComp;
    @Basic
    @Column(name = "orig_schd_late_fee", nullable = true, precision = 0)
    private Integer origSchdLateFee;
    @Basic
    @Column(name = "orig_schd_amt", nullable = false, precision = 0)
    private int origSchdAmt;
    @Basic
    @Column(name = "schd_prin", nullable = false, precision = 0)
    private int schdPrin;
    @Basic
    @Column(name = "schd_int", nullable = false, precision = 0)
    private int schdInt;
    @Basic
    @Column(name = "schd_guarantee_fee", nullable = false, precision = 0)
    private int schdGuaranteeFee;
    @Basic
    @Column(name = "schd_amt", nullable = true, precision = 0)
    private Integer schdAmt;
    @Basic
    @Column(name = "ctd_prin", nullable = true, precision = 0)
    private Integer ctdPrin;
    @Basic
    @Column(name = "ctd_int", nullable = true, precision = 0)
    private Integer ctdInt;
    @Basic
    @Column(name = "ctd_pen", nullable = true, precision = 0)
    private Integer ctdPen;
    @Basic
    @Column(name = "ctd_comp", nullable = true, precision = 0)
    private Integer ctdComp;
    @Basic
    @Column(name = "ctd_late_fee", nullable = true, precision = 0)
    private Integer ctdLateFee;
    @Basic
    @Column(name = "ctd_guarantee_fee", nullable = true, precision = 0)
    private Integer ctdGuaranteeFee;
    @Basic
    @Column(name = "acru_int", nullable = true, precision = 0)
    private Integer acruInt;
    @Basic
    @Column(name = "acru_pen", nullable = true, precision = 0)
    private Integer acruPen;
    @Basic
    @Column(name = "acru_comp", nullable = true, precision = 0)
    private Integer acruComp;
    @Basic
    @Column(name = "coup_prin", nullable = true, precision = 0)
    private Integer coupPrin;
    @Basic
    @Column(name = "coup_int", nullable = true, precision = 0)
    private Integer coupInt;
    @Basic
    @Column(name = "coup_guar_fee", nullable = true, precision = 0)
    private Integer coupGuarFee;
    @Basic
    @Column(name = "coup_amt", nullable = true, precision = 0)
    private Integer coupAmt;
    @Basic
    @Column(name = "tot_int", nullable = true, precision = 0)
    private Integer totInt;
    @Basic
    @Column(name = "tot_pen", nullable = true, precision = 0)
    private Integer totPen;
    @Basic
    @Column(name = "tot_comp", nullable = true, precision = 0)
    private Integer totComp;
    @Basic
    @Column(name = "tot_late_fee", nullable = true, precision = 0)
    private Integer totLateFee;
    @Basic
    @Column(name = "accting_int", nullable = true, precision = 0)
    private Integer acctingInt;
    @Basic
    @Column(name = "accting_pen", nullable = true, precision = 0)
    private Integer acctingPen;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "paid_out_date", nullable = true)
    private Date paidOutDate;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "paid_out_time", nullable = true)
    private Date paidOutTime;
    @Basic
    @Column(name = "int_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal intRate;
    @Basic
    @Column(name = "pen_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal penRate;
    @Basic
    @Column(name = "comp_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal compRate;
    @Basic
    @Column(name = "adj_prin", nullable = true, precision = 0)
    private Integer adjPrin;
    @Basic
    @Column(name = "adj_int", nullable = true, precision = 0)
    private Integer adjInt;
    @Basic
    @Column(name = "adj_guar_fee", nullable = true, precision = 0)
    private Integer adjGuarFee;
    @Basic
    @Column(name = "adj_pen", nullable = true, precision = 0)
    private Integer adjPen;
    @Basic
    @Column(name = "adj_comp", nullable = true, precision = 0)
    private Integer adjComp;
    @Basic
    @Column(name = "adj_late_fee", nullable = true, precision = 0)
    private Integer adjLateFee;
    @Basic
    @Column(name = "adj_pre_fee", nullable = true, precision = 0)
    private Integer adjPreFee;
    @Basic
    @Column(name = "adj_amt", nullable = true, precision = 0)
    private Integer adjAmt;
    @Basic
    @Column(name = "schd_total_prin", nullable = false, precision = 0)
    private int schdTotalPrin;
    @Basic
    @Column(name = "schd_total_int", nullable = false, precision = 0)
    private int schdTotalInt;
    @Basic
    @Column(name = "schd_total_guar_fee", nullable = false, precision = 0)
    private int schdTotalGuarFee;
    @Basic
    @Column(name = "schd_total_pen", nullable = false, precision = 0)
    private int schdTotalPen;
    @Basic
    @Column(name = "schd_total_comp", nullable = false, precision = 0)
    private int schdTotalComp;
    @Basic
    @Column(name = "schd_total_late_fee", nullable = false, precision = 0)
    private int schdTotalLateFee;
    @Basic
    @Column(name = "schd_total_pre_fee", nullable = false, precision = 0)
    private int schdTotalPreFee;
    @Basic
    @Column(name = "paid_prin", nullable = true, precision = 0)
    private Integer paidPrin;
    @Basic
    @Column(name = "paid_int", nullable = true, precision = 0)
    private Integer paidInt;
    @Basic
    @Column(name = "paid_pen", nullable = true, precision = 0)
    private Integer paidPen;
    @Basic
    @Column(name = "paid_late_fee", nullable = true, precision = 0)
    private Integer paidLateFee;
    @Basic
    @Column(name = "paid_comp", nullable = true, precision = 0)
    private Integer paidComp;
    @Basic
    @Column(name = "paid_guarantee_fee", nullable = true, precision = 0)
    private Integer paidGuaranteeFee;
    @Basic
    @Column(name = "paid_pre_fee", nullable = true, precision = 0)
    private Integer paidPreFee;
    @Basic
    @Column(name = "unpaid_prin", nullable = true, precision = 0)
    private Integer unpaidPrin;
    @Basic
    @Column(name = "unpaid_int", nullable = true, precision = 0)
    private Integer unpaidInt;
    @Basic
    @Column(name = "unpaid_guar_fee", nullable = true, precision = 0)
    private Integer unpaidGuarFee;
    @Basic
    @Column(name = "unpaid_pen", nullable = true, precision = 0)
    private Integer unpaidPen;
    @Basic
    @Column(name = "unpaid_comp", nullable = true, precision = 0)
    private Integer unpaidComp;
    @Basic
    @Column(name = "unpaid_late_fee", nullable = true, precision = 0)
    private Integer unpaidLateFee;
    @Basic
    @Column(name = "unpaid_pre_fee", nullable = true, precision = 0)
    private Integer unpaidPreFee;
    @Basic
    @Column(name = "deduct_type", nullable = true, length = 50)
    private String deductType;
    @Basic
    @Column(name = "overdue_stage", nullable = true, length = 10)
    private String overdueStage;
    @Basic
    @Column(name = "hst_max_overdue_stage", nullable = true, length = 10)
    private String hstMaxOverdueStage;
    @Basic
    @Column(name = "overdue_days", nullable = true)
    private Integer overdueDays;
    @Basic
    @Column(name = "hst_max_overdue_days", nullable = true)
    private Integer hstMaxOverdueDays;
    @Basic
    @Column(name = "term_deal_type", nullable = true, length = 1)
    private String termDealType;
    @Basic
    @Column(name = "refund_int", nullable = true, precision = 0)
    private Integer refundInt;
    @Basic
    @Column(name = "refund_prin", nullable = true, precision = 0)
    private Integer refundPrin;
    @Basic
    @Column(name = "refund_guar_fee", nullable = true, precision = 0)
    private Integer refundGuarFee;
    @Basic
    @Column(name = "return_deposit_bal", nullable = true, precision = 0)
    private Integer returnDepositBal;
    @Basic
    @Column(name = "pay_flag", nullable = false, length = 1)
    private String payFlag;
    @Basic
    @Column(name = "out_account", nullable = false, length = 1)
    private String outAccount;
    @Basic
    @Column(name = "compensated", nullable = false, length = 1)
    private String compensated;
    @Basic
    @Column(name = "buyback", nullable = false, length = 1)
    private String buyback;
    @Basic
    @Column(name = "fund", nullable = true, length = 45)
    private String fund;
    @Basic
    @Column(name = "asset_id", nullable = true, length = 45)
    private String assetId;
    @Basic
    @Column(name = "schd_total_amt", nullable = false, precision = 0)
    private int schdTotalAmt;
    @Basic
    @Column(name = "paid_amt", nullable = true, precision = 0)
    private Integer paidAmt;
    @Basic
    @Column(name = "unpaid_amt", nullable = true, precision = 0)
    private Integer unpaidAmt;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "last_pen_at", nullable = true, precision = 0)
    private Date lastPenAt;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "last_accting_at", nullable = true, precision = 0)
    private Date lastAcctingAt;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "out_account_at", nullable = true, precision = 0)
    private Date outAccountAt;
}
