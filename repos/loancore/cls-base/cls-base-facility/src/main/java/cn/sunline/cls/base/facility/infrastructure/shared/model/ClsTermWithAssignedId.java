package cn.sunline.cls.base.facility.infrastructure.shared.model;

import cn.sunline.cls.param.enums.TermDealType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TermType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.UniqueConstraint;
import javax.persistence.Version;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import cn.sunline.common.annotation.LogicalName;

/**
 * @author kite-maven-plugin
 * 借据期供信息表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("借据期供信息表")
@DynamicInsert(true)
@DynamicUpdate(true)
@Table(name = "cls_term", uniqueConstraints = {@UniqueConstraint(columnNames = {"term_id"})})
public class ClsTermWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("借据期供编号")
    @Column(name = "term_id", nullable = false, length = 45)
    private String termId;

    @LogicalName("机构编号")
    @Column(name = "org", nullable = false, length = 12)
    private String org;

    @LogicalName("贷款登记编号")
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;

    @LogicalName("客户编号")
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;

    @LogicalName("借款账户编号")
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;

    @LogicalName("客户唯一标识")
    @Column(name = "uid", nullable = true, length = 36)
    private String uid;

    @LogicalName("账期")
    @Column(name = "stmt_no", nullable = true, length = 6)
    private String stmtNo;

    @LogicalName("借据编号")
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;

    @LogicalName("产品代码")
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;

    @LogicalName("子产品代码")
    @Column(name = "product_sub_cd", nullable = false, length = 80)
    private String productSubCd;

    @Enumerated(EnumType.STRING)
    @LogicalName("期供类型")
    @Column(name = "term_type", nullable = false)
    private TermType termType;

    @LogicalName("期数")
    @Column(name = "term_no", nullable = false)
    private Integer termNo;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("到期还款日")
    @Column(name = "pmt_due_date", nullable = false)
    private Date pmtDueDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("宽限日")
    @Column(name = "grace_date", nullable = false)
    private Date graceDate;

    @Enumerated(EnumType.STRING)
    @LogicalName("期供状态")
    @Column(name = "term_status", nullable = false)
    private TermStatus termStatus;

    @LogicalName("账龄")
    @Column(name = "age_cd", nullable = false, length = 1)
    private String ageCd;

    @LogicalName("当前余额")
    @Column(name = "due_bal", nullable = false, precision = 19, scale = 0)
    private BigDecimal dueBal;

    @LogicalName("原始应还本金")
    @Column(name = "orig_schd_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal origSchdPrin;

    @LogicalName("原始应还利息")
    @Column(name = "orig_schd_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal origSchdInt;

    @LogicalName("原始应还担保费")
    @Column(name = "orig_schd_guar_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal origSchdGuarFee;

    @LogicalName("原始应还金额")
    @Column(name = "orig_schd_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal origSchdAmt;

    @LogicalName("应还本金")
    @Column(name = "schd_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal schdPrin;

    @LogicalName("应还利息")
    @Column(name = "schd_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal schdInt;

    @LogicalName("应还贷款服务费")
    @Column(name = "schd_loan_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal schdLoanServFee;

    @LogicalName("应还分期服务费")
    @Column(name = "schd_term_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal schdTermServFee;

    @LogicalName("应还担保费")
    @Column(name = "schd_guarantee_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal schdGuaranteeFee;

    @LogicalName("应还其他费用")
    @Column(name = "schd_term_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal schdTermFee;

    @LogicalName("应还金额")
    @Column(name = "schd_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal schdAmt;

    @LogicalName("当期本金")
    @Column(name = "ctd_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdPrin;

    @LogicalName("往期本金")
    @Column(name = "past_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal pastPrin;

    @LogicalName("当期利息")
    @Column(name = "ctd_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdInt;

    @LogicalName("累计利息")
    @Column(name = "acru_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal acruInt;

    @LogicalName("当期逾期利息")
    @Column(name = "ctd_int_delay", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdIntDelay;

    @LogicalName("累计逾期利息")
    @Column(name = "acru_int_delay", nullable = false, precision = 19, scale = 0)
    private BigDecimal acruIntDelay;

    @LogicalName("当期罚息")
    @Column(name = "ctd_pen", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdPen;

    @LogicalName("累计罚息")
    @Column(name = "acru_pen", nullable = false, precision = 19, scale = 0)
    private BigDecimal acruPen;

    @LogicalName("挪用罚息")
    @Column(name = "ctd_pen_purpose", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdPenPurpose;

    @LogicalName("累计挪用罚息")
    @Column(name = "acru_pen_purpose", nullable = false, precision = 19, scale = 0)
    private BigDecimal acruPenPurpose;

    @LogicalName("往期复利")
    @Column(name = "ctd_comp", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdComp;

    @LogicalName("累计复利")
    @Column(name = "acru_comp", nullable = false, precision = 19, scale = 0)
    private BigDecimal acruComp;

    @LogicalName("当期罚金")
    @Column(name = "ctd_mulct_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdMulctFee;

    @LogicalName("当期滞纳金")
    @Column(name = "ctd_late_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdLateFee;

    @LogicalName("当期手续费")
    @Column(name = "ctd_txn_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdTxnFee;

    @LogicalName("当期贷款服务费")
    @Column(name = "ctd_loan_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdLoanServFee;

    @LogicalName("当期分期服务费")
    @Column(name = "ctd_term_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdTermServFee;

    @LogicalName("当期担保费")
    @Column(name = "ctd_guarantee_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdGuaranteeFee;

    @LogicalName("当期其他费用")
    @Column(name = "ctd_term_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdTermFee;

    @LogicalName("优惠本金")
    @Column(name = "coup_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal coupPrin;

    @LogicalName("优惠利息")
    @Column(name = "coup_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal coupInt;

    @LogicalName("优惠担保费")
    @Column(name = "coup_guar_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal coupGuarFee;

    @LogicalName("优惠金额")
    @Column(name = "coup_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal coupAmt;

    @LogicalName("减免本金")
    @Column(name = "wav_prin", nullable = true, precision = 19, scale = 0)
    private BigDecimal wavPrin;

    @LogicalName("减免利息")
    @Column(name = "wav_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavInt;

    @LogicalName("减免罚息")
    @Column(name = "wav_pen", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavPen;

    @LogicalName("减免复利")
    @Column(name = "wav_comp", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavComp;

    @LogicalName("减免罚金")
    @Column(name = "wav_mulct_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavMulctFee;

    @LogicalName("减免滞纳金")
    @Column(name = "wav_late_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavLateFee;

    @LogicalName("减免手续费")
    @Column(name = "wav_txn_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavTxnFee;

    @LogicalName("贷款服务费减免")
    @Column(name = "wav_loan_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavLoanServFee;

    @LogicalName("分期服务费减免")
    @Column(name = "wav_term_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavTermServFee;

    @LogicalName("担保费减免")
    @Column(name = "wav_guarantee_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavGuaranteeFee;

    @LogicalName("其他费用减免")
    @Column(name = "wav_term_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavTermFee;

    @LogicalName("减免金额")
    @Column(name = "wav_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal wavAmt;

    @LogicalName("利息累计")
    @Column(name = "tot_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal totInt;

    @LogicalName("罚息累计")
    @Column(name = "tot_pen", nullable = false, precision = 19, scale = 0)
    private BigDecimal totPen;

    @LogicalName("复利累计")
    @Column(name = "tot_comp", nullable = false, precision = 19, scale = 0)
    private BigDecimal totComp;

    @LogicalName("罚金累计")
    @Column(name = "tot_mulct_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal totMulctFee;

    @LogicalName("滞纳金累计")
    @Column(name = "tot_late_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal totLateFee;

    @LogicalName("手续费累计")
    @Column(name = "tot_txn_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal totTxnFee;

    @LogicalName("在途利息")
    @Column(name = "transit_int", nullable = false, precision = 16, scale = 8)
    private BigDecimal transitInt;

    @LogicalName("在途逾期利息")
    @Column(name = "transit_int_delay", nullable = false, precision = 16, scale = 8)
    private BigDecimal transitIntDelay;

    @LogicalName("在途罚息")
    @Column(name = "transit_pen", nullable = false, precision = 16, scale = 8)
    private BigDecimal transitPen;

    @LogicalName("在途挪用罚息")
    @Column(name = "transit_pen_purpose", nullable = false, precision = 16, scale = 8)
    private BigDecimal transitPenPurpose;

    @LogicalName("在途复利")
    @Column(name = "transit_comp", nullable = false, precision = 16, scale = 8)
    private BigDecimal transitComp;

    @LogicalName("在途罚金")
    @Column(name = "transit_mulct_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal transitMulctFee;

    @LogicalName("在途滞纳金")
    @Column(name = "transit_late_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal transitLateFee;

    @LogicalName("计提利息")
    @Column(name = "accting_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal acctingInt;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("业务日期")
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("结清日期")
    @Column(name = "paid_out_date", nullable = true)
    private Date paidOutDate;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("结清时间")
    @Column(name = "paid_out_time", nullable = true)
    private Date paidOutTime;

    @LogicalName("协议利率")
    @Column(name = "int_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal intRate;

    @LogicalName("计提罚息")
    @Column(name = "accting_pen", nullable = true, precision = 19, scale = 0)
    private BigDecimal acctingPen;

    @LogicalName("罚息利率")
    @Column(name = "pen_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal penRate;

    @LogicalName("二档罚息利率")
    @Column(name = "pen_up_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal penUpRate;

    @LogicalName("挪用罚息利率")
    @Column(name = "pen_purpose_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal penPurposeRate;

    @LogicalName("复利利率")
    @Column(name = "comp_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal compRate;

    @LogicalName("历史最大逾期阶段")
    @Column(name = "hst_max_overdue_stage", nullable = true, length = 10)
    private String hstMaxOverdueStage;

    @LogicalName("逾期阶段")
    @Column(name = "over_due_stage", nullable = true, length = 10)
    private String overDueStage;

    @LogicalName("本金调整金额")
    @Column(name = "adj_prin", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjPrin;

    @LogicalName("利息调整金额")
    @Column(name = "adj_int", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjInt;

    @LogicalName("担保费调整金额")
    @Column(name = "adj_guar_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjGuarFee;

    @LogicalName("罚息调整金额")
    @Column(name = "adj_pen", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjPen;

    @LogicalName("复利调整金额")
    @Column(name = "adj_comp", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjComp;

    @LogicalName("违约金调整金额")
    @Column(name = "adj_late_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjLateFee;

    @LogicalName("调整提前结清手续费")
    @Column(name = "adj_pre_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjPreFee;

    @LogicalName("调整总金额")
    @Column(name = "adj_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal adjAmt;

    @LogicalName("应还本金")
    @Column(name = "schd_total_prin", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalPrin;

    @LogicalName("应还利息")
    @Column(name = "schd_total_int", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalInt;

    @LogicalName("应还担保费")
    @Column(name = "schd_total_guar_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalGuarFee;

    @LogicalName("应还罚息")
    @Column(name = "schd_total_pen", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalPen;

    @LogicalName("应还复利")
    @Column(name = "schd_total_comp", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalComp;

    @LogicalName("应还违约金")
    @Column(name = "schd_total_late_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalLateFee;

    @LogicalName("应还提前结清手续费")
    @Column(name = "schd_total_pre_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalPreFee;

    @LogicalName("已还本金")
    @Column(name = "paid_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidPrin;

    @LogicalName("已还利息")
    @Column(name = "paid_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidInt;

    @LogicalName("已还罚息")
    @Column(name = "paid_pen", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidPen;

    @LogicalName("已还罚金")
    @Column(name = "paid_mulct_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidMulctFee;

    @LogicalName("已还滞纳金")
    @Column(name = "paid_late_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidLateFee;

    @LogicalName("已还手续费")
    @Column(name = "paid_txn_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidTxnFee;

    @LogicalName("已还复利")
    @Column(name = "paid_comp", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidComp;

    @LogicalName("已还贷款服务费")
    @Column(name = "paid_loan_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidLoanServFee;

    @LogicalName("已还分期服务费")
    @Column(name = "paid_term_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidTermServFee;

    @LogicalName("已还担保费")
    @Column(name = "paid_guarantee_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidGuaranteeFee;

    @LogicalName("已还其他费用")
    @Column(name = "paid_term_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidTermFee;

    @LogicalName("已还提前结清手续费")
    @Column(name = "paid_pre_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal paidPreFee;

    @LogicalName("已还金额")
    @Column(name = "paid_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidAmt;

    @LogicalName("未还本金")
    @Column(name = "unpaid_prin", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidPrin;

    @LogicalName("未还利息")
    @Column(name = "unpaid_int", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidInt;

    @LogicalName("未还担保费")
    @Column(name = "unpaid_guar_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidGuarFee;

    @LogicalName("未还罚息")
    @Column(name = "unpaid_pen", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidPen;

    @LogicalName("未还复利")
    @Column(name = "unpaid_comp", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidComp;

    @LogicalName("还款方式")
    @Column(name = "deduct_type", nullable = true, length = 50)
    private String deductType;

    @LogicalName("未还违约金")
    @Column(name = "unpaid_late_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidLateFee;

    @LogicalName("未还提前结清手续费")
    @Column(name = "unpaid_pre_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidPreFee;

    @LogicalName("逾期天数")
    @Column(name = "overdue_days", nullable = true)
    private Integer overdueDays;

    @LogicalName("当期罚息")
    @Column(name = "penalty_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal penaltyAmt;

    @LogicalName("当期复利")
    @Column(name = "comp_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal compAmt;

    @Enumerated(EnumType.STRING)
    @LogicalName("期供处理类型")
    @Column(name = "term_deal_type", nullable = true)
    private TermDealType termDealType;

    @LogicalName("当期退货利息")
    @Column(name = "refund_int", nullable = true, precision = 19, scale = 0)
    private BigDecimal refundInt;

    @LogicalName("当期退货本金")
    @Column(name = "refund_prin", nullable = true, precision = 19, scale = 0)
    private BigDecimal refundPrin;

    @LogicalName("当期退货担保费")
    @Column(name = "refund_guar_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal refundGuarFee;

    @LogicalName("退货溢缴款")
    @Column(name = "return_deposit_bal", nullable = true, precision = 19, scale = 0)
    private BigDecimal returnDepositBal;

    @LogicalName("原始应还罚息")
    @Column(name = "orig_schd_pen", nullable = true, precision = 19, scale = 0)
    private BigDecimal origSchdPen;

    @LogicalName("原始应还复利")
    @Column(name = "orig_schd_comp", nullable = true, precision = 19, scale = 0)
    private BigDecimal origSchdComp;

    @LogicalName("原始应还违约金")
    @Column(name = "orig_schd_late_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal origSchdLateFee;

    @LogicalName("原始应还提前还款手续费")
    @Column(name = "orig_schd_pre_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal origSchdPreFee;

    @LogicalName("放款应付总金额")
    @Column(name = "orig_loan_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal origLoanAmt;

    @LogicalName("应还总金额")
    @Column(name = "schd_total_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalAmt;

    @LogicalName("未还总金额")
    @Column(name = "unpaid_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidAmt;

    @LogicalName("支付标识")
    @Column(name = "pay_flag", nullable = false, length = 1)
    private String payFlag;

    @LogicalName("创建人")
    @Column(name = "created_by", nullable = false, length = 32)
    private String createdBy;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("创建时间")
    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("更新时间")
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;

    @LogicalName("更新人")
    @Column(name = "updated_by", nullable = false, length = 32)
    private String updatedBy;

    @LogicalName("乐观锁版本号")
    @Column(name = "jpa_version", nullable = false)
    @Version
    private Integer jpaVersion;

    @LogicalName("原始资产管理咨询费")
    @Column(name="orig_schd_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal origSchdAmcFee;

    @LogicalName("应还资产管理咨询费")
    @Column(name="schd_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal schdAmcFee;

    @LogicalName("应还资产管理咨询费")
    @Column(name="schd_total_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal schdTotalAmcFee;

    @LogicalName("优惠资产管理咨询费")
    @Column(name="coup_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal coupAmcFee;

    @LogicalName("调整资产管理咨询费")
    @Column(name="adj_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal adjAmcFee;

    @LogicalName("已还资产管理咨询费")
    @Column(name="paid_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal paidAmcFee;

    @LogicalName("待还资产管理咨询费")
    @Column(name="unpaid_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal unpaidAmcFee;

    @LogicalName("当前资产管理咨询费")
    @Column(name="ctd_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal ctdAmcFee;

    /**
     * <p>ID</p>
     */
    public Long getId() {
        return id;
    }

    /**
     * <p>ID</p>
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * <p>借据期供编号</p>
     * <p>借据期供编号</p>
     */
    public String getTermId() {
        return termId;
    }

    /**
     * <p>借据期供编号</p>
     * <p>借据期供编号</p>
     */
    public void setTermId(String termId) {
        this.termId = termId;
    }

    /**
     * <p>机构编号</p>
     */
    public String getOrg() {
        return org;
    }

    /**
     * <p>机构编号</p>
     */
    public void setOrg(String org) {
        this.org = org;
    }

    /**
     * <p>贷款登记编号</p>
     */
    public String getLoanRegId() {
        return loanRegId;
    }

    /**
     * <p>贷款登记编号</p>
     */
    public void setLoanRegId(String loanRegId) {
        this.loanRegId = loanRegId;
    }

    /**
     * <p>客户编号</p>
     */
    public String getCustId() {
        return custId;
    }

    /**
     * <p>客户编号</p>
     */
    public void setCustId(String custId) {
        this.custId = custId;
    }

    /**
     * <p>借款账户编号</p>
     * <p>借款账户编号</p>
     */
    public String getLoanAcctNo() {
        return loanAcctNo;
    }

    /**
     * <p>借款账户编号</p>
     * <p>借款账户编号</p>
     */
    public void setLoanAcctNo(String loanAcctNo) {
        this.loanAcctNo = loanAcctNo;
    }

    /**
     * <p>客户唯一标识</p>
     */
    public String getUid() {
        return uid;
    }

    /**
     * <p>客户唯一标识</p>
     */
    public void setUid(String uid) {
        this.uid = uid;
    }

    /**
     * <p>账期</p>
     */
    public String getStmtNo() {
        return stmtNo;
    }

    /**
     * <p>账期</p>
     */
    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }

    /**
     * <p>借据编号</p>
     */
    public String getBillNo() {
        return billNo;
    }

    /**
     * <p>借据编号</p>
     */
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    /**
     * <p>产品代码</p>
     */
    public String getProductCd() {
        return productCd;
    }

    /**
     * <p>产品代码</p>
     */
    public void setProductCd(String productCd) {
        this.productCd = productCd;
    }

    /**
     * <p>子产品代码</p>
     */
    public String getProductSubCd() {
        return productSubCd;
    }

    /**
     * <p>子产品代码</p>
     */
    public void setProductSubCd(String productSubCd) {
        this.productSubCd = productSubCd;
    }

    /**
     * <p>期供类型</p>
     */
    public TermType getTermType() {
        return termType;
    }

    /**
     * <p>期供类型</p>
     */
    public void setTermType(TermType termType) {
        this.termType = termType;
    }

    /**
     * <p>期数</p>
     */
    public Integer getTermNo() {
        return termNo;
    }

    /**
     * <p>期数</p>
     */
    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    /**
     * <p>到期还款日</p>
     */
    public Date getPmtDueDate() {
        return pmtDueDate;
    }

    /**
     * <p>到期还款日</p>
     */
    public void setPmtDueDate(Date pmtDueDate) {
        this.pmtDueDate = pmtDueDate;
    }

    /**
     * <p>宽限日</p>
     */
    public Date getGraceDate() {
        return graceDate;
    }

    /**
     * <p>宽限日</p>
     */
    public void setGraceDate(Date graceDate) {
        this.graceDate = graceDate;
    }

    /**
     * <p>期供状态</p>
     */
    public TermStatus getTermStatus() {
        return termStatus;
    }

    /**
     * <p>期供状态</p>
     */
    public void setTermStatus(TermStatus termStatus) {
        this.termStatus = termStatus;
    }

    /**
     * <p>账龄</p>
     */
    public String getAgeCd() {
        return ageCd;
    }

    /**
     * <p>账龄</p>
     */
    public void setAgeCd(String ageCd) {
        this.ageCd = ageCd;
    }

    /**
     * <p>当前余额</p>
     */
    public BigDecimal getDueBal() {
        return dueBal;
    }

    /**
     * <p>当前余额</p>
     */
    public void setDueBal(BigDecimal dueBal) {
        this.dueBal = dueBal;
    }

    /**
     * <p>原始应还本金</p>
     */
    public BigDecimal getOrigSchdPrin() {
        return origSchdPrin;
    }

    /**
     * <p>原始应还本金</p>
     */
    public void setOrigSchdPrin(BigDecimal origSchdPrin) {
        this.origSchdPrin = origSchdPrin;
    }

    /**
     * <p>原始应还利息</p>
     */
    public BigDecimal getOrigSchdInt() {
        return origSchdInt;
    }

    /**
     * <p>原始应还利息</p>
     */
    public void setOrigSchdInt(BigDecimal origSchdInt) {
        this.origSchdInt = origSchdInt;
    }

    /**
     * <p>原始应还担保费</p>
     */
    public BigDecimal getOrigSchdGuarFee() {
        return origSchdGuarFee;
    }

    /**
     * <p>原始应还担保费</p>
     */
    public void setOrigSchdGuarFee(BigDecimal origSchdGuarFee) {
        this.origSchdGuarFee = origSchdGuarFee;
    }

    /**
     * <p>原始应还金额</p>
     */
    public BigDecimal getOrigSchdAmt() {
        return origSchdAmt;
    }

    /**
     * <p>原始应还金额</p>
     */
    public void setOrigSchdAmt(BigDecimal origSchdAmt) {
        this.origSchdAmt = origSchdAmt;
    }

    /**
     * <p>应还本金</p>
     */
    public BigDecimal getSchdPrin() {
        return schdPrin;
    }

    /**
     * <p>应还本金</p>
     */
    public void setSchdPrin(BigDecimal schdPrin) {
        this.schdPrin = schdPrin;
    }

    /**
     * <p>应还利息</p>
     */
    public BigDecimal getSchdInt() {
        return schdInt;
    }

    /**
     * <p>应还利息</p>
     */
    public void setSchdInt(BigDecimal schdInt) {
        this.schdInt = schdInt;
    }

    /**
     * <p>应还贷款服务费</p>
     */
    public BigDecimal getSchdLoanServFee() {
        return schdLoanServFee;
    }

    /**
     * <p>应还贷款服务费</p>
     */
    public void setSchdLoanServFee(BigDecimal schdLoanServFee) {
        this.schdLoanServFee = schdLoanServFee;
    }

    /**
     * <p>应还分期服务费</p>
     */
    public BigDecimal getSchdTermServFee() {
        return schdTermServFee;
    }

    /**
     * <p>应还分期服务费</p>
     */
    public void setSchdTermServFee(BigDecimal schdTermServFee) {
        this.schdTermServFee = schdTermServFee;
    }

    /**
     * <p>应还担保费</p>
     */
    public BigDecimal getSchdGuaranteeFee() {
        return schdGuaranteeFee;
    }

    /**
     * <p>应还担保费</p>
     */
    public void setSchdGuaranteeFee(BigDecimal schdGuaranteeFee) {
        this.schdGuaranteeFee = schdGuaranteeFee;
    }

    /**
     * <p>应还其他费用</p>
     */
    public BigDecimal getSchdTermFee() {
        return schdTermFee;
    }

    /**
     * <p>应还其他费用</p>
     */
    public void setSchdTermFee(BigDecimal schdTermFee) {
        this.schdTermFee = schdTermFee;
    }

    /**
     * <p>应还金额</p>
     */
    public BigDecimal getSchdAmt() {
        return schdAmt;
    }

    /**
     * <p>应还金额</p>
     */
    public void setSchdAmt(BigDecimal schdAmt) {
        this.schdAmt = schdAmt;
    }

    /**
     * <p>当期本金</p>
     */
    public BigDecimal getCtdPrin() {
        return ctdPrin;
    }

    /**
     * <p>当期本金</p>
     */
    public void setCtdPrin(BigDecimal ctdPrin) {
        this.ctdPrin = ctdPrin;
    }

    /**
     * <p>往期本金</p>
     */
    public BigDecimal getPastPrin() {
        return pastPrin;
    }

    /**
     * <p>往期本金</p>
     */
    public void setPastPrin(BigDecimal pastPrin) {
        this.pastPrin = pastPrin;
    }

    /**
     * <p>当期利息</p>
     */
    public BigDecimal getCtdInt() {
        return ctdInt;
    }

    /**
     * <p>当期利息</p>
     */
    public void setCtdInt(BigDecimal ctdInt) {
        this.ctdInt = ctdInt;
    }

    /**
     * <p>累计利息</p>
     */
    public BigDecimal getAcruInt() {
        return acruInt;
    }

    /**
     * <p>累计利息</p>
     */
    public void setAcruInt(BigDecimal acruInt) {
        this.acruInt = acruInt;
    }

    /**
     * <p>当期逾期利息</p>
     */
    public BigDecimal getCtdIntDelay() {
        return ctdIntDelay;
    }

    /**
     * <p>当期逾期利息</p>
     */
    public void setCtdIntDelay(BigDecimal ctdIntDelay) {
        this.ctdIntDelay = ctdIntDelay;
    }

    /**
     * <p>累计逾期利息</p>
     */
    public BigDecimal getAcruIntDelay() {
        return acruIntDelay;
    }

    /**
     * <p>累计逾期利息</p>
     */
    public void setAcruIntDelay(BigDecimal acruIntDelay) {
        this.acruIntDelay = acruIntDelay;
    }

    /**
     * <p>当期罚息</p>
     */
    public BigDecimal getCtdPen() {
        return ctdPen;
    }

    /**
     * <p>当期罚息</p>
     */
    public void setCtdPen(BigDecimal ctdPen) {
        this.ctdPen = ctdPen;
    }

    /**
     * <p>累计罚息</p>
     */
    public BigDecimal getAcruPen() {
        return acruPen;
    }

    /**
     * <p>累计罚息</p>
     */
    public void setAcruPen(BigDecimal acruPen) {
        this.acruPen = acruPen;
    }

    /**
     * <p>挪用罚息</p>
     */
    public BigDecimal getCtdPenPurpose() {
        return ctdPenPurpose;
    }

    /**
     * <p>挪用罚息</p>
     */
    public void setCtdPenPurpose(BigDecimal ctdPenPurpose) {
        this.ctdPenPurpose = ctdPenPurpose;
    }

    /**
     * <p>累计挪用罚息</p>
     */
    public BigDecimal getAcruPenPurpose() {
        return acruPenPurpose;
    }

    /**
     * <p>累计挪用罚息</p>
     */
    public void setAcruPenPurpose(BigDecimal acruPenPurpose) {
        this.acruPenPurpose = acruPenPurpose;
    }

    /**
     * <p>往期复利</p>
     */
    public BigDecimal getCtdComp() {
        return ctdComp;
    }

    /**
     * <p>往期复利</p>
     */
    public void setCtdComp(BigDecimal ctdComp) {
        this.ctdComp = ctdComp;
    }

    /**
     * <p>累计复利</p>
     */
    public BigDecimal getAcruComp() {
        return acruComp;
    }

    /**
     * <p>累计复利</p>
     */
    public void setAcruComp(BigDecimal acruComp) {
        this.acruComp = acruComp;
    }

    /**
     * <p>当期罚金</p>
     */
    public BigDecimal getCtdMulctFee() {
        return ctdMulctFee;
    }

    /**
     * <p>当期罚金</p>
     */
    public void setCtdMulctFee(BigDecimal ctdMulctFee) {
        this.ctdMulctFee = ctdMulctFee;
    }

    /**
     * <p>当期滞纳金</p>
     */
    public BigDecimal getCtdLateFee() {
        return ctdLateFee;
    }

    /**
     * <p>当期滞纳金</p>
     */
    public void setCtdLateFee(BigDecimal ctdLateFee) {
        this.ctdLateFee = ctdLateFee;
    }

    /**
     * <p>当期手续费</p>
     */
    public BigDecimal getCtdTxnFee() {
        return ctdTxnFee;
    }

    /**
     * <p>当期手续费</p>
     */
    public void setCtdTxnFee(BigDecimal ctdTxnFee) {
        this.ctdTxnFee = ctdTxnFee;
    }

    /**
     * <p>当期贷款服务费</p>
     */
    public BigDecimal getCtdLoanServFee() {
        return ctdLoanServFee;
    }

    /**
     * <p>当期贷款服务费</p>
     */
    public void setCtdLoanServFee(BigDecimal ctdLoanServFee) {
        this.ctdLoanServFee = ctdLoanServFee;
    }

    /**
     * <p>当期分期服务费</p>
     */
    public BigDecimal getCtdTermServFee() {
        return ctdTermServFee;
    }

    /**
     * <p>当期分期服务费</p>
     */
    public void setCtdTermServFee(BigDecimal ctdTermServFee) {
        this.ctdTermServFee = ctdTermServFee;
    }

    /**
     * <p>当期担保费</p>
     */
    public BigDecimal getCtdGuaranteeFee() {
        return ctdGuaranteeFee;
    }

    /**
     * <p>当期担保费</p>
     */
    public void setCtdGuaranteeFee(BigDecimal ctdGuaranteeFee) {
        this.ctdGuaranteeFee = ctdGuaranteeFee;
    }

    /**
     * <p>当期其他费用</p>
     */
    public BigDecimal getCtdTermFee() {
        return ctdTermFee;
    }

    /**
     * <p>当期其他费用</p>
     */
    public void setCtdTermFee(BigDecimal ctdTermFee) {
        this.ctdTermFee = ctdTermFee;
    }

    /**
     * <p>优惠本金</p>
     */
    public BigDecimal getCoupPrin() {
        return coupPrin;
    }

    /**
     * <p>优惠本金</p>
     */
    public void setCoupPrin(BigDecimal coupPrin) {
        this.coupPrin = coupPrin;
    }

    /**
     * <p>优惠利息</p>
     */
    public BigDecimal getCoupInt() {
        return coupInt;
    }

    /**
     * <p>优惠利息</p>
     */
    public void setCoupInt(BigDecimal coupInt) {
        this.coupInt = coupInt;
    }

    /**
     * <p>优惠担保费</p>
     */
    public BigDecimal getCoupGuarFee() {
        return coupGuarFee;
    }

    /**
     * <p>优惠担保费</p>
     */
    public void setCoupGuarFee(BigDecimal coupGuarFee) {
        this.coupGuarFee = coupGuarFee;
    }

    /**
     * <p>优惠金额</p>
     */
    public BigDecimal getCoupAmt() {
        return coupAmt;
    }

    /**
     * <p>优惠金额</p>
     */
    public void setCoupAmt(BigDecimal coupAmt) {
        this.coupAmt = coupAmt;
    }

    /**
     * <p>减免本金</p>
     */
    public BigDecimal getWavPrin() {
        return wavPrin;
    }

    /**
     * <p>减免本金</p>
     */
    public void setWavPrin(BigDecimal wavPrin) {
        this.wavPrin = wavPrin;
    }

    /**
     * <p>减免利息</p>
     */
    public BigDecimal getWavInt() {
        return wavInt;
    }

    /**
     * <p>减免利息</p>
     */
    public void setWavInt(BigDecimal wavInt) {
        this.wavInt = wavInt;
    }

    /**
     * <p>减免罚息</p>
     */
    public BigDecimal getWavPen() {
        return wavPen;
    }

    /**
     * <p>减免罚息</p>
     */
    public void setWavPen(BigDecimal wavPen) {
        this.wavPen = wavPen;
    }

    /**
     * <p>减免复利</p>
     */
    public BigDecimal getWavComp() {
        return wavComp;
    }

    /**
     * <p>减免复利</p>
     */
    public void setWavComp(BigDecimal wavComp) {
        this.wavComp = wavComp;
    }

    /**
     * <p>减免罚金</p>
     */
    public BigDecimal getWavMulctFee() {
        return wavMulctFee;
    }

    /**
     * <p>减免罚金</p>
     */
    public void setWavMulctFee(BigDecimal wavMulctFee) {
        this.wavMulctFee = wavMulctFee;
    }

    /**
     * <p>减免滞纳金</p>
     */
    public BigDecimal getWavLateFee() {
        return wavLateFee;
    }

    /**
     * <p>减免滞纳金</p>
     */
    public void setWavLateFee(BigDecimal wavLateFee) {
        this.wavLateFee = wavLateFee;
    }

    /**
     * <p>减免手续费</p>
     */
    public BigDecimal getWavTxnFee() {
        return wavTxnFee;
    }

    /**
     * <p>减免手续费</p>
     */
    public void setWavTxnFee(BigDecimal wavTxnFee) {
        this.wavTxnFee = wavTxnFee;
    }

    /**
     * <p>贷款服务费减免</p>
     */
    public BigDecimal getWavLoanServFee() {
        return wavLoanServFee;
    }

    /**
     * <p>贷款服务费减免</p>
     */
    public void setWavLoanServFee(BigDecimal wavLoanServFee) {
        this.wavLoanServFee = wavLoanServFee;
    }

    /**
     * <p>分期服务费减免</p>
     */
    public BigDecimal getWavTermServFee() {
        return wavTermServFee;
    }

    /**
     * <p>分期服务费减免</p>
     */
    public void setWavTermServFee(BigDecimal wavTermServFee) {
        this.wavTermServFee = wavTermServFee;
    }

    /**
     * <p>担保费减免</p>
     */
    public BigDecimal getWavGuaranteeFee() {
        return wavGuaranteeFee;
    }

    /**
     * <p>担保费减免</p>
     */
    public void setWavGuaranteeFee(BigDecimal wavGuaranteeFee) {
        this.wavGuaranteeFee = wavGuaranteeFee;
    }

    /**
     * <p>其他费用减免</p>
     */
    public BigDecimal getWavTermFee() {
        return wavTermFee;
    }

    /**
     * <p>其他费用减免</p>
     */
    public void setWavTermFee(BigDecimal wavTermFee) {
        this.wavTermFee = wavTermFee;
    }

    /**
     * <p>减免金额</p>
     */
    public BigDecimal getWavAmt() {
        return wavAmt;
    }

    /**
     * <p>减免金额</p>
     */
    public void setWavAmt(BigDecimal wavAmt) {
        this.wavAmt = wavAmt;
    }

    /**
     * <p>利息累计</p>
     */
    public BigDecimal getTotInt() {
        return totInt;
    }

    /**
     * <p>利息累计</p>
     */
    public void setTotInt(BigDecimal totInt) {
        this.totInt = totInt;
    }

    /**
     * <p>罚息累计</p>
     */
    public BigDecimal getTotPen() {
        return totPen;
    }

    /**
     * <p>罚息累计</p>
     */
    public void setTotPen(BigDecimal totPen) {
        this.totPen = totPen;
    }

    /**
     * <p>复利累计</p>
     */
    public BigDecimal getTotComp() {
        return totComp;
    }

    /**
     * <p>复利累计</p>
     */
    public void setTotComp(BigDecimal totComp) {
        this.totComp = totComp;
    }

    /**
     * <p>罚金累计</p>
     */
    public BigDecimal getTotMulctFee() {
        return totMulctFee;
    }

    /**
     * <p>罚金累计</p>
     */
    public void setTotMulctFee(BigDecimal totMulctFee) {
        this.totMulctFee = totMulctFee;
    }

    /**
     * <p>滞纳金累计</p>
     */
    public BigDecimal getTotLateFee() {
        return totLateFee;
    }

    /**
     * <p>滞纳金累计</p>
     */
    public void setTotLateFee(BigDecimal totLateFee) {
        this.totLateFee = totLateFee;
    }

    /**
     * <p>手续费累计</p>
     */
    public BigDecimal getTotTxnFee() {
        return totTxnFee;
    }

    /**
     * <p>手续费累计</p>
     */
    public void setTotTxnFee(BigDecimal totTxnFee) {
        this.totTxnFee = totTxnFee;
    }

    /**
     * <p>在途利息</p>
     */
    public BigDecimal getTransitInt() {
        return transitInt;
    }

    /**
     * <p>在途利息</p>
     */
    public void setTransitInt(BigDecimal transitInt) {
        this.transitInt = transitInt;
    }

    /**
     * <p>在途逾期利息</p>
     */
    public BigDecimal getTransitIntDelay() {
        return transitIntDelay;
    }

    /**
     * <p>在途逾期利息</p>
     */
    public void setTransitIntDelay(BigDecimal transitIntDelay) {
        this.transitIntDelay = transitIntDelay;
    }

    /**
     * <p>在途罚息</p>
     */
    public BigDecimal getTransitPen() {
        return transitPen;
    }

    /**
     * <p>在途罚息</p>
     */
    public void setTransitPen(BigDecimal transitPen) {
        this.transitPen = transitPen;
    }

    /**
     * <p>在途挪用罚息</p>
     */
    public BigDecimal getTransitPenPurpose() {
        return transitPenPurpose;
    }

    /**
     * <p>在途挪用罚息</p>
     */
    public void setTransitPenPurpose(BigDecimal transitPenPurpose) {
        this.transitPenPurpose = transitPenPurpose;
    }

    /**
     * <p>在途复利</p>
     */
    public BigDecimal getTransitComp() {
        return transitComp;
    }

    /**
     * <p>在途复利</p>
     */
    public void setTransitComp(BigDecimal transitComp) {
        this.transitComp = transitComp;
    }

    /**
     * <p>在途罚金</p>
     */
    public BigDecimal getTransitMulctFee() {
        return transitMulctFee;
    }

    /**
     * <p>在途罚金</p>
     */
    public void setTransitMulctFee(BigDecimal transitMulctFee) {
        this.transitMulctFee = transitMulctFee;
    }

    /**
     * <p>在途滞纳金</p>
     */
    public BigDecimal getTransitLateFee() {
        return transitLateFee;
    }

    /**
     * <p>在途滞纳金</p>
     */
    public void setTransitLateFee(BigDecimal transitLateFee) {
        this.transitLateFee = transitLateFee;
    }

    /**
     * <p>计提利息</p>
     */
    public BigDecimal getAcctingInt() {
        return acctingInt;
    }

    /**
     * <p>计提利息</p>
     */
    public void setAcctingInt(BigDecimal acctingInt) {
        this.acctingInt = acctingInt;
    }

    /**
     * <p>业务日期</p>
     */
    public Date getSetupDate() {
        return setupDate;
    }

    /**
     * <p>业务日期</p>
     */
    public void setSetupDate(Date setupDate) {
        this.setupDate = setupDate;
    }

    /**
     * <p>结清日期</p>
     */
    public Date getPaidOutDate() {
        return paidOutDate;
    }

    /**
     * <p>结清日期</p>
     */
    public void setPaidOutDate(Date paidOutDate) {
        this.paidOutDate = paidOutDate;
    }

    /**
     * <p>结清时间</p>
     */
    public Date getPaidOutTime() {
        return paidOutTime;
    }

    /**
     * <p>结清时间</p>
     */
    public void setPaidOutTime(Date paidOutTime) {
        this.paidOutTime = paidOutTime;
    }

    /**
     * <p>协议利率</p>
     */
    public BigDecimal getIntRate() {
        return intRate;
    }

    /**
     * <p>协议利率</p>
     */
    public void setIntRate(BigDecimal intRate) {
        this.intRate = intRate;
    }

    /**
     * <p>计提罚息</p>
     */
    public BigDecimal getAcctingPen() {
        return acctingPen;
    }

    /**
     * <p>计提罚息</p>
     */
    public void setAcctingPen(BigDecimal acctingPen) {
        this.acctingPen = acctingPen;
    }

    /**
     * <p>罚息利率</p>
     */
    public BigDecimal getPenRate() {
        return penRate;
    }

    /**
     * <p>罚息利率</p>
     */
    public void setPenRate(BigDecimal penRate) {
        this.penRate = penRate;
    }

    /**
     * <p>二档罚息利率</p>
     */
    public BigDecimal getPenUpRate() {
        return penUpRate;
    }

    /**
     * <p>二档罚息利率</p>
     */
    public void setPenUpRate(BigDecimal penUpRate) {
        this.penUpRate = penUpRate;
    }

    /**
     * <p>挪用罚息利率</p>
     */
    public BigDecimal getPenPurposeRate() {
        return penPurposeRate;
    }

    /**
     * <p>挪用罚息利率</p>
     */
    public void setPenPurposeRate(BigDecimal penPurposeRate) {
        this.penPurposeRate = penPurposeRate;
    }

    /**
     * <p>复利利率</p>
     */
    public BigDecimal getCompRate() {
        return compRate;
    }

    /**
     * <p>复利利率</p>
     */
    public void setCompRate(BigDecimal compRate) {
        this.compRate = compRate;
    }

    /**
     * <p>历史最大逾期阶段</p>
     * <p>M0、M1、M2等</p>
     */
    public String getHstMaxOverdueStage() {
        return hstMaxOverdueStage;
    }

    /**
     * <p>历史最大逾期阶段</p>
     * <p>M0、M1、M2等</p>
     */
    public void setHstMaxOverdueStage(String hstMaxOverdueStage) {
        this.hstMaxOverdueStage = hstMaxOverdueStage;
    }

    /**
     * <p>逾期阶段</p>
     */
    public String getOverDueStage() {
        return overDueStage;
    }

    /**
     * <p>逾期阶段</p>
     */
    public void setOverDueStage(String overDueStage) {
        this.overDueStage = overDueStage;
    }

    /**
     * <p>本金调整金额</p>
     */
    public BigDecimal getAdjPrin() {
        return adjPrin;
    }

    /**
     * <p>本金调整金额</p>
     */
    public void setAdjPrin(BigDecimal adjPrin) {
        this.adjPrin = adjPrin;
    }

    /**
     * <p>利息调整金额</p>
     */
    public BigDecimal getAdjInt() {
        return adjInt;
    }

    /**
     * <p>利息调整金额</p>
     */
    public void setAdjInt(BigDecimal adjInt) {
        this.adjInt = adjInt;
    }

    /**
     * <p>担保费调整金额</p>
     */
    public BigDecimal getAdjGuarFee() {
        return adjGuarFee;
    }

    /**
     * <p>担保费调整金额</p>
     */
    public void setAdjGuarFee(BigDecimal adjGuarFee) {
        this.adjGuarFee = adjGuarFee;
    }

    /**
     * <p>罚息调整金额</p>
     */
    public BigDecimal getAdjPen() {
        return adjPen;
    }

    /**
     * <p>罚息调整金额</p>
     */
    public void setAdjPen(BigDecimal adjPen) {
        this.adjPen = adjPen;
    }

    /**
     * <p>复利调整金额</p>
     */
    public BigDecimal getAdjComp() {
        return adjComp;
    }

    /**
     * <p>复利调整金额</p>
     */
    public void setAdjComp(BigDecimal adjComp) {
        this.adjComp = adjComp;
    }

    /**
     * <p>违约金调整金额</p>
     */
    public BigDecimal getAdjLateFee() {
        return adjLateFee;
    }

    /**
     * <p>违约金调整金额</p>
     */
    public void setAdjLateFee(BigDecimal adjLateFee) {
        this.adjLateFee = adjLateFee;
    }

    /**
     * <p>调整提前结清手续费</p>
     */
    public BigDecimal getAdjPreFee() {
        return adjPreFee;
    }

    /**
     * <p>调整提前结清手续费</p>
     */
    public void setAdjPreFee(BigDecimal adjPreFee) {
        this.adjPreFee = adjPreFee;
    }

    /**
     * <p>调整总金额</p>
     */
    public BigDecimal getAdjAmt() {
        return adjAmt;
    }

    /**
     * <p>调整总金额</p>
     */
    public void setAdjAmt(BigDecimal adjAmt) {
        this.adjAmt = adjAmt;
    }

    /**
     * <p>应还本金</p>
     * <p>数禾大数据抽数使用</p>
     */
    public BigDecimal getSchdTotalPrin() {
        return schdTotalPrin;
    }

    /**
     * <p>应还本金</p>
     * <p>数禾大数据抽数使用</p>
     */
    public void setSchdTotalPrin(BigDecimal schdTotalPrin) {
        this.schdTotalPrin = schdTotalPrin;
    }

    /**
     * <p>应还利息</p>
     */
    public BigDecimal getSchdTotalInt() {
        return schdTotalInt;
    }

    /**
     * <p>应还利息</p>
     */
    public void setSchdTotalInt(BigDecimal schdTotalInt) {
        this.schdTotalInt = schdTotalInt;
    }

    /**
     * <p>应还担保费</p>
     */
    public BigDecimal getSchdTotalGuarFee() {
        return schdTotalGuarFee;
    }

    /**
     * <p>应还担保费</p>
     */
    public void setSchdTotalGuarFee(BigDecimal schdTotalGuarFee) {
        this.schdTotalGuarFee = schdTotalGuarFee;
    }

    /**
     * <p>应还罚息</p>
     */
    public BigDecimal getSchdTotalPen() {
        return schdTotalPen;
    }

    /**
     * <p>应还罚息</p>
     */
    public void setSchdTotalPen(BigDecimal schdTotalPen) {
        this.schdTotalPen = schdTotalPen;
    }

    /**
     * <p>应还复利</p>
     */
    public BigDecimal getSchdTotalComp() {
        return schdTotalComp;
    }

    /**
     * <p>应还复利</p>
     */
    public void setSchdTotalComp(BigDecimal schdTotalComp) {
        this.schdTotalComp = schdTotalComp;
    }

    /**
     * <p>应还违约金</p>
     */
    public BigDecimal getSchdTotalLateFee() {
        return schdTotalLateFee;
    }

    /**
     * <p>应还违约金</p>
     */
    public void setSchdTotalLateFee(BigDecimal schdTotalLateFee) {
        this.schdTotalLateFee = schdTotalLateFee;
    }

    /**
     * <p>应还提前结清手续费</p>
     */
    public BigDecimal getSchdTotalPreFee() {
        return schdTotalPreFee;
    }

    /**
     * <p>应还提前结清手续费</p>
     */
    public void setSchdTotalPreFee(BigDecimal schdTotalPreFee) {
        this.schdTotalPreFee = schdTotalPreFee;
    }

    /**
     * <p>已还本金</p>
     */
    public BigDecimal getPaidPrin() {
        return paidPrin;
    }

    /**
     * <p>已还本金</p>
     */
    public void setPaidPrin(BigDecimal paidPrin) {
        this.paidPrin = paidPrin;
    }

    /**
     * <p>已还利息</p>
     */
    public BigDecimal getPaidInt() {
        return paidInt;
    }

    /**
     * <p>已还利息</p>
     */
    public void setPaidInt(BigDecimal paidInt) {
        this.paidInt = paidInt;
    }

    /**
     * <p>已还罚息</p>
     */
    public BigDecimal getPaidPen() {
        return paidPen;
    }

    /**
     * <p>已还罚息</p>
     */
    public void setPaidPen(BigDecimal paidPen) {
        this.paidPen = paidPen;
    }

    /**
     * <p>已还罚金</p>
     */
    public BigDecimal getPaidMulctFee() {
        return paidMulctFee;
    }

    /**
     * <p>已还罚金</p>
     */
    public void setPaidMulctFee(BigDecimal paidMulctFee) {
        this.paidMulctFee = paidMulctFee;
    }

    /**
     * <p>已还滞纳金</p>
     */
    public BigDecimal getPaidLateFee() {
        return paidLateFee;
    }

    /**
     * <p>已还滞纳金</p>
     */
    public void setPaidLateFee(BigDecimal paidLateFee) {
        this.paidLateFee = paidLateFee;
    }

    /**
     * <p>已还手续费</p>
     */
    public BigDecimal getPaidTxnFee() {
        return paidTxnFee;
    }

    /**
     * <p>已还手续费</p>
     */
    public void setPaidTxnFee(BigDecimal paidTxnFee) {
        this.paidTxnFee = paidTxnFee;
    }

    /**
     * <p>已还复利</p>
     */
    public BigDecimal getPaidComp() {
        return paidComp;
    }

    /**
     * <p>已还复利</p>
     */
    public void setPaidComp(BigDecimal paidComp) {
        this.paidComp = paidComp;
    }

    /**
     * <p>已还贷款服务费</p>
     */
    public BigDecimal getPaidLoanServFee() {
        return paidLoanServFee;
    }

    /**
     * <p>已还贷款服务费</p>
     */
    public void setPaidLoanServFee(BigDecimal paidLoanServFee) {
        this.paidLoanServFee = paidLoanServFee;
    }

    /**
     * <p>已还分期服务费</p>
     */
    public BigDecimal getPaidTermServFee() {
        return paidTermServFee;
    }

    /**
     * <p>已还分期服务费</p>
     */
    public void setPaidTermServFee(BigDecimal paidTermServFee) {
        this.paidTermServFee = paidTermServFee;
    }

    /**
     * <p>已还担保费</p>
     */
    public BigDecimal getPaidGuaranteeFee() {
        return paidGuaranteeFee;
    }

    /**
     * <p>已还担保费</p>
     */
    public void setPaidGuaranteeFee(BigDecimal paidGuaranteeFee) {
        this.paidGuaranteeFee = paidGuaranteeFee;
    }

    /**
     * <p>已还其他费用</p>
     */
    public BigDecimal getPaidTermFee() {
        return paidTermFee;
    }

    /**
     * <p>已还其他费用</p>
     */
    public void setPaidTermFee(BigDecimal paidTermFee) {
        this.paidTermFee = paidTermFee;
    }

    /**
     * <p>已还提前结清手续费</p>
     */
    public BigDecimal getPaidPreFee() {
        return paidPreFee;
    }

    /**
     * <p>已还提前结清手续费</p>
     */
    public void setPaidPreFee(BigDecimal paidPreFee) {
        this.paidPreFee = paidPreFee;
    }

    /**
     * <p>已还金额</p>
     */
    public BigDecimal getPaidAmt() {
        return paidAmt;
    }

    /**
     * <p>已还金额</p>
     */
    public void setPaidAmt(BigDecimal paidAmt) {
        this.paidAmt = paidAmt;
    }

    /**
     * <p>未还本金</p>
     */
    public BigDecimal getUnpaidPrin() {
        return unpaidPrin;
    }

    /**
     * <p>未还本金</p>
     */
    public void setUnpaidPrin(BigDecimal unpaidPrin) {
        this.unpaidPrin = unpaidPrin;
    }

    /**
     * <p>未还利息</p>
     */
    public BigDecimal getUnpaidInt() {
        return unpaidInt;
    }

    /**
     * <p>未还利息</p>
     */
    public void setUnpaidInt(BigDecimal unpaidInt) {
        this.unpaidInt = unpaidInt;
    }

    /**
     * <p>未还担保费</p>
     */
    public BigDecimal getUnpaidGuarFee() {
        return unpaidGuarFee;
    }

    /**
     * <p>未还担保费</p>
     */
    public void setUnpaidGuarFee(BigDecimal unpaidGuarFee) {
        this.unpaidGuarFee = unpaidGuarFee;
    }

    /**
     * <p>未还罚息</p>
     */
    public BigDecimal getUnpaidPen() {
        return unpaidPen;
    }

    /**
     * <p>未还罚息</p>
     */
    public void setUnpaidPen(BigDecimal unpaidPen) {
        this.unpaidPen = unpaidPen;
    }

    /**
     * <p>未还复利</p>
     */
    public BigDecimal getUnpaidComp() {
        return unpaidComp;
    }

    /**
     * <p>未还复利</p>
     */
    public void setUnpaidComp(BigDecimal unpaidComp) {
        this.unpaidComp = unpaidComp;
    }

    /**
     * <p>还款方式</p>
     */
    public String getDeductType() {
        return deductType;
    }

    /**
     * <p>还款方式</p>
     */
    public void setDeductType(String deductType) {
        this.deductType = deductType;
    }

    /**
     * <p>未还违约金</p>
     */
    public BigDecimal getUnpaidLateFee() {
        return unpaidLateFee;
    }

    /**
     * <p>未还违约金</p>
     */
    public void setUnpaidLateFee(BigDecimal unpaidLateFee) {
        this.unpaidLateFee = unpaidLateFee;
    }

    /**
     * <p>未还提前结清手续费</p>
     */
    public BigDecimal getUnpaidPreFee() {
        return unpaidPreFee;
    }

    /**
     * <p>未还提前结清手续费</p>
     */
    public void setUnpaidPreFee(BigDecimal unpaidPreFee) {
        this.unpaidPreFee = unpaidPreFee;
    }

    /**
     * <p>逾期天数</p>
     */
    public Integer getOverdueDays() {
        return overdueDays;
    }

    /**
     * <p>逾期天数</p>
     */
    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }

    /**
     * <p>当期罚息</p>
     * <p>当期罚息金额，不包含宽限期内罚息</p>
     */
    public BigDecimal getPenaltyAmt() {
        return penaltyAmt;
    }

    /**
     * <p>当期罚息</p>
     * <p>当期罚息金额，不包含宽限期内罚息</p>
     */
    public void setPenaltyAmt(BigDecimal penaltyAmt) {
        this.penaltyAmt = penaltyAmt;
    }

    /**
     * <p>当期复利</p>
     * <p>当期复利金额，不包含宽限期内罚息</p>
     */
    public BigDecimal getCompAmt() {
        return compAmt;
    }

    /**
     * <p>当期复利</p>
     * <p>当期复利金额，不包含宽限期内罚息</p>
     */
    public void setCompAmt(BigDecimal compAmt) {
        this.compAmt = compAmt;
    }

    /**
     * <p>期供处理类型</p>
     */
    public TermDealType getTermDealType() {
        return termDealType;
    }

    /**
     * <p>期供处理类型</p>
     */
    public void setTermDealType(TermDealType termDealType) {
        this.termDealType = termDealType;
    }

    /**
     * <p>当期退货利息</p>
     */
    public BigDecimal getRefundInt() {
        return refundInt;
    }

    /**
     * <p>当期退货利息</p>
     */
    public void setRefundInt(BigDecimal refundInt) {
        this.refundInt = refundInt;
    }

    /**
     * <p>当期退货本金</p>
     */
    public BigDecimal getRefundPrin() {
        return refundPrin;
    }

    /**
     * <p>当期退货本金</p>
     */
    public void setRefundPrin(BigDecimal refundPrin) {
        this.refundPrin = refundPrin;
    }

    /**
     * <p>当期退货担保费</p>
     */
    public BigDecimal getRefundGuarFee() {
        return refundGuarFee;
    }

    /**
     * <p>当期退货担保费</p>
     */
    public void setRefundGuarFee(BigDecimal refundGuarFee) {
        this.refundGuarFee = refundGuarFee;
    }

    /**
     * <p>退货溢缴款</p>
     */
    public BigDecimal getReturnDepositBal() {
        return returnDepositBal;
    }

    /**
     * <p>退货溢缴款</p>
     */
    public void setReturnDepositBal(BigDecimal returnDepositBal) {
        this.returnDepositBal = returnDepositBal;
    }

    /**
     * <p>原始应还罚息</p>
     */
    public BigDecimal getOrigSchdPen() {
        return origSchdPen;
    }

    /**
     * <p>原始应还罚息</p>
     */
    public void setOrigSchdPen(BigDecimal origSchdPen) {
        this.origSchdPen = origSchdPen;
    }

    /**
     * <p>原始应还复利</p>
     */
    public BigDecimal getOrigSchdComp() {
        return origSchdComp;
    }

    /**
     * <p>原始应还复利</p>
     */
    public void setOrigSchdComp(BigDecimal origSchdComp) {
        this.origSchdComp = origSchdComp;
    }

    /**
     * <p>原始应还违约金</p>
     */
    public BigDecimal getOrigSchdLateFee() {
        return origSchdLateFee;
    }

    /**
     * <p>原始应还违约金</p>
     */
    public void setOrigSchdLateFee(BigDecimal origSchdLateFee) {
        this.origSchdLateFee = origSchdLateFee;
    }

    /**
     * <p>原始应还提前还款手续费</p>
     */
    public BigDecimal getOrigSchdPreFee() {
        return origSchdPreFee;
    }

    /**
     * <p>原始应还提前还款手续费</p>
     */
    public void setOrigSchdPreFee(BigDecimal origSchdPreFee) {
        this.origSchdPreFee = origSchdPreFee;
    }

    /**
     * <p>放款应付总金额</p>
     */
    public BigDecimal getOrigLoanAmt() {
        return origLoanAmt;
    }

    /**
     * <p>放款应付总金额</p>
     */
    public void setOrigLoanAmt(BigDecimal origLoanAmt) {
        this.origLoanAmt = origLoanAmt;
    }

    /**
     * <p>应还总金额</p>
     */
    public BigDecimal getSchdTotalAmt() {
        return schdTotalAmt;
    }

    /**
     * <p>应还总金额</p>
     */
    public void setSchdTotalAmt(BigDecimal schdTotalAmt) {
        this.schdTotalAmt = schdTotalAmt;
    }

    /**
     * <p>未还总金额</p>
     */
    public BigDecimal getUnpaidAmt() {
        return unpaidAmt;
    }

    /**
     * <p>未还总金额</p>
     */
    public void setUnpaidAmt(BigDecimal unpaidAmt) {
        this.unpaidAmt = unpaidAmt;
    }

    /**
     * <p>支付标识</p>
     */
    public String getPayFlag() {
        return payFlag;
    }

    /**
     * <p>支付标识</p>
     */
    public void setPayFlag(String payFlag) {
        this.payFlag = payFlag;
    }

    /**
     * <p>创建人</p>
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * <p>创建人</p>
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * <p>创建时间</p>
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * <p>创建时间</p>
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * <p>更新时间</p>
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * <p>更新时间</p>
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * <p>更新人</p>
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * <p>更新人</p>
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * <p>乐观锁版本号</p>
     */
    public Integer getJpaVersion() {
        return jpaVersion;
    }

    /**
     * <p>乐观锁版本号</p>
     */
    public void setJpaVersion(Integer jpaVersion) {
        this.jpaVersion = jpaVersion;
    }

    /**
     * <p>原始资产管理咨询费</p>
     * <p>原始资产管理咨询费</p>
     */
    public BigDecimal getOrigSchdAmcFee() {
        return origSchdAmcFee;
    }

    /**
     * <p>原始资产管理咨询费</p>
     * <p>原始资产管理咨询费</p>
     */
    public void setOrigSchdAmcFee(BigDecimal origSchdAmcFee) {
        this.origSchdAmcFee = origSchdAmcFee;
    }

    /**
     * <p>应还资产管理咨询费</p>
     * <p>应还资产管理咨询费</p>
     */
    public BigDecimal getSchdAmcFee() {
        return schdAmcFee;
    }

    /**
     * <p>应还资产管理咨询费</p>
     * <p>应还资产管理咨询费</p>
     */
    public void setSchdAmcFee(BigDecimal schdAmcFee) {
        this.schdAmcFee = schdAmcFee;
    }

    /**
     * <p>应还资产管理咨询费</p>
     * <p>应还资产管理咨询费</p>
     */
    public BigDecimal getSchdTotalAmcFee() {
        return schdTotalAmcFee;
    }

    /**
     * <p>应还资产管理咨询费</p>
     * <p>应还资产管理咨询费</p>
     */
    public void setSchdTotalAmcFee(BigDecimal schdTotalAmcFee) {
        this.schdTotalAmcFee = schdTotalAmcFee;
    }

    /**
     * <p>优惠资产管理咨询费</p>
     * <p>优惠资产管理咨询费</p>
     */
    public BigDecimal getCoupAmcFee() {
        return coupAmcFee;
    }

    /**
     * <p>优惠资产管理咨询费</p>
     * <p>优惠资产管理咨询费</p>
     */
    public void setCoupAmcFee(BigDecimal coupAmcFee) {
        this.coupAmcFee = coupAmcFee;
    }

    /**
     * <p>调整资产管理咨询费</p>
     * <p>调整资产管理咨询费</p>
     */
    public BigDecimal getAdjAmcFee() {
        return adjAmcFee;
    }

    /**
     * <p>调整资产管理咨询费</p>
     * <p>调整资产管理咨询费</p>
     */
    public void setAdjAmcFee(BigDecimal adjAmcFee) {
        this.adjAmcFee = adjAmcFee;
    }

    /**
     * <p>已还资产管理咨询费</p>
     * <p>已还资产管理咨询费</p>
     */
    public BigDecimal getPaidAmcFee() {
        return paidAmcFee;
    }

    /**
     * <p>已还资产管理咨询费</p>
     * <p>已还资产管理咨询费</p>
     */
    public void setPaidAmcFee(BigDecimal paidAmcFee) {
        this.paidAmcFee = paidAmcFee;
    }

    /**
     * <p>待还资产管理咨询费</p>
     * <p>待还资产管理咨询费</p>
     */
    public BigDecimal getUnpaidAmcFee() {
        return unpaidAmcFee;
    }

    /**
     * <p>待还资产管理咨询费</p>
     * <p>待还资产管理咨询费</p>
     */
    public void setUnpaidAmcFee(BigDecimal unpaidAmcFee) {
        this.unpaidAmcFee = unpaidAmcFee;
    }

    /**
     * <p>当前资产管理咨询费</p>
     * <p>当前资产管理咨询费</p>
     */
    public BigDecimal getCtdAmcFee() {
        return ctdAmcFee;
    }

    /**
     * <p>当前资产管理咨询费</p>
     * <p>当前资产管理咨询费</p>
     */
    public void setCtdAmcFee(BigDecimal ctdAmcFee) {
        this.ctdAmcFee = ctdAmcFee;
    }

}