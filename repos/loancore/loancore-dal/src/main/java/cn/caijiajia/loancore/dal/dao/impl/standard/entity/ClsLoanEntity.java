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
@Table(name = "cls_loan")
public class ClsLoanEntity extends BaseEntity {
    @Basic
    @Column(name = "org", nullable = false, length = 12)
    private String org;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;
    @Basic
    @Column(name = "ex_biz_order_id", nullable = false, length = 64)
    private String exBizOrderId;
    @Basic
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;
    @Basic
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;
    @Basic
    @Column(name = "product_sub_cd", nullable = true, length = 80)
    private String productSubCd;
    @Basic
    @Column(name = "loan_term", nullable = false)
    private int loanTerm;
    @Basic
    @Column(name = "init_term", nullable = false)
    private int initTerm;
    @Basic
    @Column(name = "loan_prin", nullable = false, precision = 0)
    private int loanPrin;
    @Basic
    @Column(name = "loan_orig_prin", nullable = false, precision = 0)
    private int loanOrigPrin;
    @Basic
    @Column(name = "repay_method", nullable = false, length = 2)
    private String repayMethod;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "withdraw_date", nullable = false)
    private Date withdrawDate;
    @Basic
    @Column(name = "withdraw_amt", nullable = false, precision = 0)
    private int withdrawAmt;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "lending_date", nullable = false)
    private Date lendingDate;
    @Basic
    @Column(name = "lending_amt", nullable = false, precision = 0)
    private int lendingAmt;
    @Basic
    @Column(name = "guarantee_fee", nullable = false, precision = 0)
    private int guaranteeFee;
    @Basic
    @Column(name = "term_no", nullable = false)
    private int termNo;
    @Basic
    @Column(name = "paid_out_term_no", nullable = false)
    private int paidOutTermNo;
    @Basic
    @Column(name = "xfr_out_prin", nullable = false, precision = 0)
    private int xfrOutPrin;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "pmt_due_date", nullable = false)
    private Date pmtDueDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "grace_date", nullable = false)
    private Date graceDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "over_due_date", nullable = true)
    private Date overDueDate;
    @Basic
    @Column(name = "over_due_term", nullable = true)
    private Integer overDueTerm;
    @Basic
    @Column(name = "over_due_prin", nullable = false, precision = 0)
    private int overDuePrin;
    @Basic
    @Column(name = "over_due_int", nullable = false, precision = 0)
    private int overDueInt;
    @Basic
    @Column(name = "over_due_pen", nullable = false, precision = 0)
    private int overDuePen;
    @Basic
    @Column(name = "over_due_comp", nullable = false, precision = 0)
    private int overDueComp;
    @Basic
    @Column(name = "over_due_late_fee", nullable = false, precision = 0)
    private int overDueLateFee;
    @Basic
    @Column(name = "over_due_guarantee_fee", nullable = false, precision = 0)
    private int overDueGuaranteeFee;
    @Basic
    @Column(name = "over_due_amt", nullable = false, precision = 0)
    private int overDueAmt;
    @Basic
    @Column(name = "paid_prin", nullable = false, precision = 0)
    private int paidPrin;
    @Basic
    @Column(name = "paid_int", nullable = false, precision = 0)
    private int paidInt;
    @Basic
    @Column(name = "paid_pen", nullable = false, precision = 0)
    private int paidPen;
    @Basic
    @Column(name = "paid_comp", nullable = false, precision = 0)
    private int paidComp;
    @Basic
    @Column(name = "paid_late_fee", nullable = false, precision = 0)
    private int paidLateFee;
    @Basic
    @Column(name = "paid_guarantee_fee", nullable = false, precision = 0)
    private int paidGuaranteeFee;
    @Basic
    @Column(name = "paid_amt", nullable = false, precision = 0)
    private int paidAmt;
    @Basic
    @Column(name = "tot_int", nullable = false, precision = 0)
    private int totInt;
    @Basic
    @Column(name = "tot_pen", nullable = false, precision = 0)
    private int totPen;
    @Basic
    @Column(name = "tot_comp", nullable = false, precision = 0)
    private int totComp;
    @Basic
    @Column(name = "tot_mulct_fee", nullable = false, precision = 0)
    private int totMulctFee;
    @Basic
    @Column(name = "tot_late_fee", nullable = false, precision = 0)
    private int totLateFee;
    @Basic
    @Column(name = "tot_txn_fee", nullable = false, precision = 0)
    private int totTxnFee;
    @Basic
    @Column(name = "loan_status", nullable = false, length = 1)
    private String loanStatus;
    @Basic
    @Column(name = "loan_status_hst", nullable = true, length = 36)
    private String loanStatusHst;
    @Basic
    @Column(name = "five_tier", nullable = false, length = 1)
    private String fiveTier;
    @Basic
    @Column(name = "five_tier_auto", nullable = false, length = 1)
    private String fiveTierAuto;
    @Basic
    @Column(name = "five_tier_manual", nullable = false, length = 1)
    private String fiveTierManual;
    @Basic
    @Column(name = "age_cd", nullable = false, length = 1)
    private String ageCd;
    @Basic
    @Column(name = "age_cd_last", nullable = false, length = 1)
    private String ageCdLast;
    @Basic
    @Column(name = "age_cd_max", nullable = false, length = 1)
    private String ageCdMax;
    @Basic
    @Column(name = "age_cd_hst", nullable = true, length = 36)
    private String ageCdHst;
    @Basic
    @Column(name = "aging_type", nullable = false, length = 1)
    private String agingType;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "next_aging_date", nullable = false)
    private Date nextAgingDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "last_aging_date", nullable = false)
    private Date lastAgingDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "last_accting_date", nullable = true)
    private Date lastAcctingDate;
    @Basic
    @Column(name = "last_loan_action", nullable = false, length = 1)
    private String lastLoanAction;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "last_action_date", nullable = false)
    private Date lastActionDate;
    @Basic
    @Column(name = "loan_action_hst", nullable = true, length = 32)
    private String loanActionHst;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "last_repay_date", nullable = true)
    private Date lastRepayDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "expire_date", nullable = false)
    private Date expireDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "init_expire_date", nullable = true)
    private Date initExpireDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "paid_out_date", nullable = true)
    private Date paidOutDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "compen_date", nullable = true)
    private Date compenDate;
    @Basic
    @Column(name = "adv_repay_prin", nullable = false, precision = 0)
    private int advRepayPrin;
    @Basic
    @Column(name = "return_amt", nullable = false, precision = 0)
    private int returnAmt;
    @Basic
    @Column(name = "return_cnt", nullable = false)
    private int returnCnt;
    @Basic
    @Column(name = "int_rate_period", nullable = false, length = 1)
    private String intRatePeriod;
    @Basic
    @Column(name = "int_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal intRate;
    @Basic
    @Column(name = "pen_radix", nullable = false, length = 64)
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
    @Column(name = "purpose", nullable = true, length = 8)
    private String purpose;
    @Basic
    @Column(name = "guar_type", nullable = true, length = 32)
    private String guarType;
    @Basic
    @Column(name = "guar_partner_cd", nullable = true, length = 100)
    private String guarPartnerCd;
    @Basic
    @Column(name = "sub_guar_partner_cd", nullable = true, length = 100)
    private String subGuarPartnerCd;
    @Basic
    @Column(name = "compen_partner_type", nullable = true, length = 16)
    private String compenPartnerType;
    @Basic
    @Column(name = "is_joint_loan", nullable = true, length = 1)
    private String isJointLoan;
    @Basic
    @Column(name = "deposit_bal", nullable = true, precision = 0)
    private Integer depositBal;
    @Basic
    @Column(name = "bank", nullable = true, length = 45)
    private String bank;
    @Basic
    @Column(name = "asset_id", nullable = true, length = 45)
    private String assetId;
    @Basic
    @Column(name = "lend_fund_id", nullable = true, length = 45)
    private String lendFundId;
    @Basic
    @Column(name = "curr_refund_amt", nullable = true, precision = 0)
    private Integer currRefundAmt;
    @Basic
    @Column(name = "sch_refund_amt", nullable = true, precision = 0)
    private Integer schRefundAmt;
    @Basic
    @Column(name = "tot_refund_amt", nullable = true, precision = 0)
    private Integer totRefundAmt;
    @Basic
    @Column(name = "tot_compensate_refund", nullable = true, precision = 0)
    private Integer totCompensateRefund;
    @Basic
    @Column(name = "over_due_stage", nullable = true, length = 10)
    private String overDueStage;
    @Basic
    @Column(name = "fund_cost_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal fundCostIntRate;
    @Basic
    @Column(name = "cut_over_due_stage", nullable = true, length = 10)
    private String cutOverDueStage;
    @Basic
    @Column(name = "bank_card_id", nullable = true, length = 50)
    private String bankCardId;
    @Basic
    @Column(name = "business_type", nullable = true, length = 45)
    private String businessType;
    @Basic
    @Column(name = "risk_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal riskIntRate;
    @Basic
    @Column(name = "external_comprehensive_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal externalComprehensiveRate;
    @Basic
    @Column(name = "cus_order_no", nullable = true, length = 45)
    private String cusOrderNo;
    @Basic
    @Column(name = "overdue_days", nullable = true)
    private Integer overdueDays;
    @Basic
    @Column(name = "ext_order_type", nullable = true, length = 32)
    private String extOrderType;
    @Basic
    @Column(name = "paid_pre_fee", nullable = true, precision = 0)
    private Integer paidPreFee;
    @Basic
    @Column(name = "coup_info", nullable = true, length = 1000)
    private String coupInfo;
    @Basic
    @Column(name = "sett_wav_amt", nullable = true, precision = 0)
    private Integer settWavAmt;
    @Basic
    @Column(name = "full_refund_ind", nullable = true, length = 1)
    private String fullRefundInd;
    @Basic
    @Column(name = "orig_schd_amt", nullable = true, precision = 0)
    private Integer origSchdAmt;
    @Basic
    @Column(name = "schd_total_amt", nullable = true, precision = 0)
    private Integer schdTotalAmt;
    @Basic
    @Column(name = "unpaid_amt", nullable = true, precision = 0)
    private Integer unpaidAmt;
    @Basic
    @Column(name = "channel", nullable = true, length = 20)
    private String channel;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "last_settle_date", nullable = true)
    private Date lastSettleDate;
    @Basic
    @Column(name = "last_settle_paid_int", nullable = true)
    private Integer lastSettlePaidInt;
    @Basic
    @Column(name = "last_settle_paid_guar_fee", nullable = true)
    private Integer lastSettlePaidGuarFee;
    @Basic
    @Column(name = "sub_component_type", nullable = true, length = 200)
    private String subComponentType;
    @Basic
    @Column(name = "outer_risk_code", nullable = true, length = 64)
    private String outerRiskCode;
    @Basic
    @Column(name = "collaborative_entity", nullable = true, length = 20)
    private String collaborativeEntity;
    @Basic
    @Column(name = "repay_method_parameter_no", nullable = true, length = 64)
    private String repayMethodParameterNo;
    @Basic
    @Column(name = "stmt_repay_date_parameter_no", nullable = true, length = 64)
    private String stmtRepayDateParameterNo;
    @Basic
    @Column(name = "mapping_repay_date_parameter_no", nullable = true, length = 64)
    private String mappingRepayDateParameterNo;
    @Basic
    @Column(name = "adjust_repay_date_parameter_no", nullable = true, length = 64)
    private String adjustRepayDateParameterNo;
    @Basic
    @Column(name = "guarantee_parameter_no", nullable = true, length = 64)
    private String guaranteeParameterNo;
    @Basic
    @Column(name = "double_guarantee_parameter_no", nullable = true, length = 64)
    private String doubleGuaranteeParameterNo;
    @Basic
    @Column(name = "pen_parameter_no", nullable = true, length = 64)
    private String penParameterNo;
    @Basic
    @Column(name = "rate_parameter_no", nullable = true, length = 64)
    private String rateParameterNo;
    @Basic
    @Column(name = "free_repay_parameter_no", nullable = true, length = 64)
    private String freeRepayParameterNo;
}
