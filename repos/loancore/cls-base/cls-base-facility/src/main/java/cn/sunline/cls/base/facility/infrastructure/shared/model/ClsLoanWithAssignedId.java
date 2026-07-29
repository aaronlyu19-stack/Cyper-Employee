package cn.sunline.cls.base.facility.infrastructure.shared.model;

import cn.sunline.cls.param.enums.*;
import cn.sunline.common.annotation.LogicalName;
import cn.sunline.common.enums.Indicator;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author kite-maven-plugin
 * 借据信息表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("借据信息表")
@Table(name = "cls_loan", uniqueConstraints = {@UniqueConstraint(columnNames = {"bill_no"})})
public class ClsLoanWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("机构编号")
    @Column(name = "org", nullable = false, length = 12)
    private String org;

    @LogicalName("借据编号")
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;

    @LogicalName("借款账户编号")
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;

    @LogicalName("客户唯一标识")
    @Column(name = "uid", nullable = true, length = 36)
    private String uid;

    @LogicalName("客户编号")
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;

    @LogicalName("外部业务订单号")
    @Column(name = "ex_biz_order_id", nullable = false, length = 64)
    private String exBizOrderId;

    @LogicalName("贷款登记编号")
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;

    @LogicalName("产品组代码")
    @Column(name = "product_group_cd", nullable = false, length = 32)
    private String productGroupCd;

    @LogicalName("产品代码")
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;

    @LogicalName("子产品代码")
    @Column(name = "product_sub_cd", nullable = false, length = 80)
    private String productSubCd;

    @Enumerated(EnumType.STRING)
    @LogicalName("贷款类型")
    @Column(name = "loan_type", nullable = true)
    private LoanType loanType;

    @LogicalName("贷款期数")
    @Column(name = "loan_term", nullable = false)
    private Integer loanTerm;

    @LogicalName("初始期数")
    @Column(name = "init_term", nullable = false)
    private Integer initTerm;

    @LogicalName("贷款本金")
    @Column(name = "loan_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal loanPrin;

    @LogicalName("贷款原始本金")
    @Column(name = "loan_orig_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal loanOrigPrin;

    @Enumerated(EnumType.STRING)
    @LogicalName("还款方式")
    @Column(name = "repay_method", nullable = false)
    private RepayMethod repayMethod;

    @LogicalName("算费方式")
    @Column(name = "calculation_method", nullable = true, length = 50)
    private String calculationMethod;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("提取日期")
    @Column(name = "withdraw_date", nullable = false)
    private Date withdrawDate;

    @LogicalName("提款金额")
    @Column(name = "withdraw_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal withdrawAmt;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("放款日期")
    @Column(name = "lending_date", nullable = false)
    private Date lendingDate;

    @LogicalName("放款金额")
    @Column(name = "lending_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal lendingAmt;

    @LogicalName("贷款服务费")
    @Column(name = "loan_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal loanServFee;

    @LogicalName("分期服务费")
    @Column(name = "term_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal termServFee;

    @LogicalName("担保费")
    @Column(name = "guarantee_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal guaranteeFee;

    @LogicalName("其他费用")
    @Column(name = "term_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal termFee;

    @LogicalName("期数")
    @Column(name = "term_no", nullable = false)
    private Integer termNo;

    @LogicalName("还清期数")
    @Column(name = "paid_out_term_no", nullable = false)
    private Integer paidOutTermNo;

    @LogicalName("未结转本金")
    @Column(name = "xfr_out_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal xfrOutPrin;

    @LogicalName("结息日")
    @Column(name = "cycle_day", nullable = false)
    private Integer cycleDay;

    @LogicalName("周期间隔")
    @Column(name = "cycle_interval", nullable = false)
    private Integer cycleInterval;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("下个结息日期")
    @Column(name = "next_cycle_date", nullable = false)
    private Date nextCycleDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("约定还款日期")
    @Column(name = "dd_date", nullable = true)
    private Date ddDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("到期还款日")
    @Column(name = "pmt_due_date", nullable = false)
    private Date pmtDueDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("宽限日")
    @Column(name = "grace_date", nullable = false)
    private Date graceDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("逾期日期")
    @Column(name = "over_due_date", nullable = true)
    private Date overDueDate;

    @LogicalName("逾期期数")
    @Column(name = "over_due_term", nullable = true)
    private Integer overDueTerm;

    @LogicalName("逾期本金")
    @Column(name = "over_due_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDuePrin;

    @LogicalName("逾期利息")
    @Column(name = "over_due_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueInt;

    @LogicalName("逾期罚息")
    @Column(name = "over_due_pen", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDuePen;

    @LogicalName("逾期复利")
    @Column(name = "over_due_comp", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueComp;

    @LogicalName("逾期罚金")
    @Column(name = "over_due_mulct_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueMulctFee;

    @LogicalName("逾期滞纳金")
    @Column(name = "over_due_late_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueLateFee;

    @LogicalName("逾期手续费")
    @Column(name = "over_due_txn_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueTxnFee;

    @LogicalName("逾期贷款服务费")
    @Column(name = "over_due_loan_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueLoanServFee;

    @LogicalName("逾期分期服务费")
    @Column(name = "over_due_term_serv_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueTermServFee;

    @LogicalName("逾期担保费")
    @Column(name = "over_due_guarantee_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueGuaranteeFee;

    @LogicalName("逾期其他费用")
    @Column(name = "over_due_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueFee;

    @LogicalName("逾期金额")
    @Column(name = "over_due_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal overDueAmt;

    @LogicalName("当期已还金额")
    @Column(name = "ctd_paid_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal ctdPaidAmt;

    @LogicalName("已还本金")
    @Column(name = "paid_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidPrin;

    @LogicalName("已还利息")
    @Column(name = "paid_int", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidInt;

    @LogicalName("已还罚息")
    @Column(name = "paid_pen", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidPen;

    @LogicalName("已还复利")
    @Column(name = "paid_comp", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidComp;

    @LogicalName("已还罚金")
    @Column(name = "paid_mulct_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidMulctFee;

    @LogicalName("已还滞纳金")
    @Column(name = "paid_late_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidLateFee;

    @LogicalName("已还手续费")
    @Column(name = "paid_txn_fee", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidTxnFee;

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

    @LogicalName("已还金额")
    @Column(name = "paid_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal paidAmt;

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

    @Enumerated(EnumType.STRING)
    @LogicalName("贷款状态")
    @Column(name = "loan_status", nullable = false)
    private LoanStatus loanStatus;

    @LogicalName("贷款状态历史")
    @Column(name = "loan_status_hst", nullable = true, length = 36)
    private String loanStatusHst;

    @Enumerated(EnumType.STRING)
    @LogicalName("五级分类")
    @Column(name = "five_tier", nullable = false)
    private FiveTier fiveTier;

    @Enumerated(EnumType.STRING)
    @LogicalName("自动五级分类")
    @Column(name = "five_tier_auto", nullable = false)
    private FiveTier fiveTierAuto;

    @Enumerated(EnumType.STRING)
    @LogicalName("人工五级分类")
    @Column(name = "five_tier_manual", nullable = false)
    private FiveTier fiveTierManual;

    @LogicalName("锁定码")
    @Column(name = "block_code", nullable = true, length = 27)
    private String blockCode;

    @LogicalName("账龄")
    @Column(name = "age_cd", nullable = false, length = 1)
    private String ageCd;

    @LogicalName("上个账龄")
    @Column(name = "age_cd_last", nullable = false, length = 1)
    private String ageCdLast;

    @LogicalName("最大账龄")
    @Column(name = "age_cd_max", nullable = false, length = 1)
    private String ageCdMax;

    @LogicalName("账龄历史")
    @Column(name = "age_cd_hst", nullable = true, length = 36)
    private String ageCdHst;

    @Enumerated(EnumType.STRING)
    @LogicalName("账龄提升方式")
    @Column(name = "aging_type", nullable = false)
    private AgingType agingType;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("下个账龄提升日期")
    @Column(name = "next_aging_date", nullable = false)
    private Date nextAgingDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("上个结息日")
    @Column(name = "last_cycle_date", nullable = true)
    private Date lastCycleDate;

    @LogicalName("上个约定还款金额")
    @Column(name = "last_dd_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal lastDdAmt;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("上个约定还款日期")
    @Column(name = "last_dd_date", nullable = true)
    private Date lastDdDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("上个账龄提升日期")
    @Column(name = "last_aging_date", nullable = false)
    private Date lastAgingDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("上个计提日期")
    @Column(name = "last_accting_date", nullable = true)
    private Date lastAcctingDate;

    @Enumerated(EnumType.STRING)
    @LogicalName("上个行动类型")
    @Column(name = "last_loan_action", nullable = false)
    private LoanAction lastLoanAction;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("上个行动日期")
    @Column(name = "last_action_date", nullable = false)
    private Date lastActionDate;

    @LogicalName("贷款行动历史")
    @Column(name = "loan_action_hst", nullable = true, length = 32)
    private String loanActionHst;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("上次还款日期")
    @Column(name = "last_repay_date", nullable = true)
    private Date lastRepayDate;

    @LogicalName("36个月还款状态")
    @Column(name = "repay_hst", nullable = true, length = 36)
    private String repayHst;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("业务日期")
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("到期日期")
    @Column(name = "expire_date", nullable = false)
    private Date expireDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("初始到期日期")
    @Column(name = "init_expire_date", nullable = true)
    private Date initExpireDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("结清日期")
    @Column(name = "paid_out_date", nullable = true)
    private Date paidOutDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("代偿日期")
    @Column(name = "compen_date", nullable = true)
    private Date compenDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("理赔日期")
    @Column(name = "claim_date", nullable = true)
    private Date claimDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("终止日期")
    @Column(name = "terminate_date", nullable = true)
    private Date terminateDate;

    @Enumerated(EnumType.STRING)
    @LogicalName("终止原因")
    @Column(name = "terminate_reason", nullable = true)
    private TerminateReason terminateReason;

    @LogicalName("提前结清本金")
    @Column(name = "adv_repay_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal advRepayPrin;

    @LogicalName("退货金额")
    @Column(name = "return_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal returnAmt;

    @LogicalName("退货笔数")
    @Column(name = "return_cnt", nullable = false)
    private Integer returnCnt;

    @Enumerated(EnumType.STRING)
    @LogicalName("入催原因")
    @Column(name = "collect_reason", nullable = true)
    private CollectionReason collectReason;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("入催日期")
    @Column(name = "collect_beg_date", nullable = true)
    private Date collectBegDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("出催日期")
    @Column(name = "collect_end_date", nullable = true)
    private Date collectEndDate;

    @LogicalName("入催次数")
    @Column(name = "collect_cnt", nullable = false)
    private Integer collectCnt;

    @LogicalName("分支机构")
    @Column(name = "owning_branch", nullable = true, length = 16)
    private String owningBranch;

    @LogicalName("分支机构名称")
    @Column(name = "owning_branch_name", nullable = true, length = 64)
    private String owningBranchName;

    @LogicalName("分支机构路径")
    @Column(name = "owning_branch_path", nullable = true, length = 128)
    private String owningBranchPath;

    @LogicalName("结息日本年修改次数")
    @Column(name = "cycle_change_cnt", nullable = false)
    private Integer cycleChangeCnt;

    @Enumerated(EnumType.STRING)
    @LogicalName("基准利率单位")
    @Column(name = "int_rate_period", nullable = false)
    private RatePeriod intRatePeriod;

    @LogicalName("协议利率")
    @Column(name = "int_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal intRate;

    @Enumerated(EnumType.STRING)
    @LogicalName("罚息计息基数")
    @Column(name = "pen_radix", nullable = false)
    private BucketRadix penRadix;

    @Enumerated(EnumType.STRING)
    @LogicalName("罚息利率单位")
    @Column(name = "pen_rate_period", nullable = false)
    private RatePeriod penRatePeriod;

    @LogicalName("罚息利率")
    @Column(name = "pen_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal penRate;

    @LogicalName("二档罚息利率")
    @Column(name = "pen_up_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal penUpRate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("罚息升档日期")
    @Column(name = "pen_up_date", nullable = true)
    private Date penUpDate;

    @LogicalName("挪用罚息利率")
    @Column(name = "pen_purpose_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal penPurposeRate;

    @Enumerated(EnumType.STRING)
    @LogicalName("复利利率单位")
    @Column(name = "comp_rate_period", nullable = true)
    private RatePeriod compRatePeriod;

    @LogicalName("复利利率")
    @Column(name = "comp_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal compRate;

    @LogicalName("贷款用途")
    @Column(name = "purpose", nullable = true, length = 8)
    private String purpose;

    @LogicalName("渠道协作方")
    @Column(name = "agent_partner_cd", nullable = true, length = 32)
    private String agentPartnerCd;

    @LogicalName("保障服务方")
    @Column(name = "guar_partner_cd", nullable = true, length = 32)
    private String guarPartnerCd;

    @Enumerated(EnumType.STRING)
    @LogicalName("代偿方类型")
    @Column(name = "compen_partner_type", nullable = true)
    private PartnerType compenPartnerType;

    @LogicalName("担保单据号")
    @Column(name = "guar_no", nullable = true, length = 32)
    private String guarNo;

    @Enumerated(EnumType.STRING)
    @LogicalName("是否联合贷款")
    @Column(name = "is_joint_loan", nullable = false)
    private Indicator isJointLoan;

    @Enumerated(EnumType.STRING)
    @LogicalName("非应计状态")
    @Column(name = "unmemo_status", nullable = false)
    private UnmemoStatus unmemoStatus;

    @LogicalName("溢缴款")
    @Column(name = "deposit_bal", nullable = true, precision = 19, scale = 0)
    private BigDecimal depositBal;

    @LogicalName("资金方")
    @Column(name = "bank", nullable = true, length = 45)
    private String bank;

    @LogicalName("资产")
    @Column(name = "asset_id", nullable = true, length = 45)
    private String assetId;

    @LogicalName("放款机构")
    @Column(name = "lend_fund_id", nullable = true, length = 45)
    private String lendFundId;

    @LogicalName("当次实际退款金额")
    @Column(name = "curr_refund_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal currRefundAmt;

    @LogicalName("累计应退款金额")
    @Column(name = "sch_refund_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal schRefundAmt;

    @LogicalName("累计实退金额")
    @Column(name = "tot_refund_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal totRefundAmt;

    @LogicalName("累计补偿退款金额")
    @Column(name = "tot_compensate_refund", nullable = true, precision = 19, scale = 0)
    private BigDecimal totCompensateRefund;

    @LogicalName("逾期阶段")
    @Column(name = "over_due_stage", nullable = true, length = 10)
    private String overDueStage;

    @LogicalName("资金方成本利率")
    @Column(name = "fund_cost_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal fundCostIntRate;

    @LogicalName("资金方靠档利率")
    @Column(name = "fund_dep_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal fundDepIntRate;

    @LogicalName("日终逾期阶段")
    @Column(name = "cut_over_due_stage", nullable = true, length = 10)
    private String cutOverDueStage;

    @LogicalName("借款卡ID")
    @Column(name = "bank_card_id", nullable = true, length = 50)
    private String bankCardId;

    @LogicalName("业务类型")
    @Column(name = "business_type", nullable = true, length = 45)
    private String businessType;

    @LogicalName("客户风险定价")
    @Column(name = "risk_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal riskIntRate;

    @LogicalName("对客订单编号")
    @Column(name = "cus_order_no", nullable = true, length = 45)
    private String cusOrderNo;

    @LogicalName("逾期天数")
    @Column(name = "overdue_days", nullable = true)
    private Integer overdueDays;

    @LogicalName("外部订单类型")
    @Column(name = "ext_order_type", nullable = true, length = 20)
    private String extOrderType;

    @LogicalName("已还提前结清手续费")
    @Column(name = "paid_pre_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal paidPreFee;

    @LogicalName("优惠券信息")
    @Column(name = "coup_info", nullable = true, length = 1000)
    private String coupInfo;

    @LogicalName("提前结清减免金额")
    @Column(name = "sett_wav_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal settWavAmt;

    @LogicalName("全部退货标识")
    @Column(name = "full_refund_ind", nullable = true, length = 1)
    private String fullRefundInd;

    @LogicalName("渠道")
    @Column(name = "channel", nullable = true, length = 20)
    private String channel;

    @LogicalName("原始应还金额")
    @Column(name = "orig_schd_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal origSchdAmt;

    @LogicalName("应还总金额")
    @Column(name = "schd_total_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal schdTotalAmt;

    @LogicalName("未还总金额")
    @Column(name = "unpaid_amt", nullable = true, precision = 19, scale = 0)
    private BigDecimal unpaidAmt;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("创建时间")
    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @LogicalName("创建人")
    @Column(name = "created_by", nullable = false, length = 32)
    private String createdBy;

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

    @LogicalName("分期归档表名，未归档时为空")
    @Column(name = "arch_table", nullable = true, length = 50)
    private String archTable;

    @LogicalName("日切标示")
    @Column(name = "cut_day_tag", nullable = true, length = 1)
    private String cutDayTag;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("最近一次结息时间")
    @Column(name = "last_settle_date", nullable = true)
    private Date lastSettleDate;

    @LogicalName("上次结息后还利息")
    @Column(name = "last_settle_paid_int", nullable = true)
    private Integer lastSettlePaidInt;

    @LogicalName("上次结息后还担保费")
    @Column(name = "last_settle_paid_guar_fee", nullable = true)
    private Integer lastSettlePaidGuarFee;

    @LogicalName("子成分字段类型")
    @Column(name = "sub_component_type", nullable = true, length = 200)
    private String subComponentType;

    @LogicalName("外部风险机构")
    @Column(name="outer_risk_code", nullable=true, length=64)
    private String outerRiskCode;

    @LogicalName("合作主体")
    @Column(name="collaborative_entity", nullable=true, length=10)
    private String collaborativeEntity;

    @LogicalName("资产管理咨询费")
    @Column(name="amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal amcFee;

    @LogicalName("逾期资产管理咨询费")
    @Column(name="over_due_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal overDueAmcFee;

    @LogicalName("已还资产管理咨询费")
    @Column(name="paid_amc_fee", nullable=true, precision=19, scale=0)
    private BigDecimal paidAmcFee;

    @LogicalName("是否AMC放款")
    @Column(name="whether_amc", nullable=true, length=2)
    private String whetherAmc;

    @LogicalName("AMC主体")
    @Column(name="amc_company", nullable=true, length=256)
    private String amcCompany;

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
     * <p>外部业务订单号</p>
     */
    public String getExBizOrderId() {
        return exBizOrderId;
    }

    /**
     * <p>外部业务订单号</p>
     */
    public void setExBizOrderId(String exBizOrderId) {
        this.exBizOrderId = exBizOrderId;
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
     * <p>产品组代码</p>
     */
    public String getProductGroupCd() {
        return productGroupCd;
    }

    /**
     * <p>产品组代码</p>
     */
    public void setProductGroupCd(String productGroupCd) {
        this.productGroupCd = productGroupCd;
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
     * <p>贷款类型</p>
     */
    public LoanType getLoanType() {
        return loanType;
    }

    /**
     * <p>贷款类型</p>
     */
    public void setLoanType(LoanType loanType) {
        this.loanType = loanType;
    }

    /**
     * <p>贷款期数</p>
     */
    public Integer getLoanTerm() {
        return loanTerm;
    }

    /**
     * <p>贷款期数</p>
     */
    public void setLoanTerm(Integer loanTerm) {
        this.loanTerm = loanTerm;
    }

    /**
     * <p>初始期数</p>
     * <p>贷款初始期数，建立借据后不再修改</p>
     */
    public Integer getInitTerm() {
        return initTerm;
    }

    /**
     * <p>初始期数</p>
     * <p>贷款初始期数，建立借据后不再修改</p>
     */
    public void setInitTerm(Integer initTerm) {
        this.initTerm = initTerm;
    }

    /**
     * <p>贷款本金</p>
     */
    public BigDecimal getLoanPrin() {
        return loanPrin;
    }

    /**
     * <p>贷款本金</p>
     */
    public void setLoanPrin(BigDecimal loanPrin) {
        this.loanPrin = loanPrin;
    }

    /**
     * <p>贷款原始本金</p>
     */
    public BigDecimal getLoanOrigPrin() {
        return loanOrigPrin;
    }

    /**
     * <p>贷款原始本金</p>
     */
    public void setLoanOrigPrin(BigDecimal loanOrigPrin) {
        this.loanOrigPrin = loanOrigPrin;
    }

    /**
     * <p>还款方式</p>
     */
    public RepayMethod getRepayMethod() {
        return repayMethod;
    }

    /**
     * <p>还款方式</p>
     */
    public void setRepayMethod(RepayMethod repayMethod) {
        this.repayMethod = repayMethod;
    }

    /**
     * <p>算费方式</p>
     * <p>算费方式 </p>
     */
    public String getCalculationMethod() {
        return calculationMethod;
    }

    /**
     * <p>算费方式</p>
     * <p>算费方式 </p>
     */
    public void setCalculationMethod(String calculationMethod) {
        this.calculationMethod = calculationMethod;
    }

    /**
     * <p>提取日期</p>
     */
    public Date getWithdrawDate() {
        return withdrawDate;
    }

    /**
     * <p>提取日期</p>
     */
    public void setWithdrawDate(Date withdrawDate) {
        this.withdrawDate = withdrawDate;
    }

    /**
     * <p>提款金额</p>
     */
    public BigDecimal getWithdrawAmt() {
        return withdrawAmt;
    }

    /**
     * <p>提款金额</p>
     */
    public void setWithdrawAmt(BigDecimal withdrawAmt) {
        this.withdrawAmt = withdrawAmt;
    }

    /**
     * <p>放款日期</p>
     */
    public Date getLendingDate() {
        return lendingDate;
    }

    /**
     * <p>放款日期</p>
     */
    public void setLendingDate(Date lendingDate) {
        this.lendingDate = lendingDate;
    }

    /**
     * <p>放款金额</p>
     */
    public BigDecimal getLendingAmt() {
        return lendingAmt;
    }

    /**
     * <p>放款金额</p>
     */
    public void setLendingAmt(BigDecimal lendingAmt) {
        this.lendingAmt = lendingAmt;
    }

    /**
     * <p>贷款服务费</p>
     */
    public BigDecimal getLoanServFee() {
        return loanServFee;
    }

    /**
     * <p>贷款服务费</p>
     */
    public void setLoanServFee(BigDecimal loanServFee) {
        this.loanServFee = loanServFee;
    }

    /**
     * <p>分期服务费</p>
     */
    public BigDecimal getTermServFee() {
        return termServFee;
    }

    /**
     * <p>分期服务费</p>
     */
    public void setTermServFee(BigDecimal termServFee) {
        this.termServFee = termServFee;
    }

    /**
     * <p>担保费</p>
     */
    public BigDecimal getGuaranteeFee() {
        return guaranteeFee;
    }

    /**
     * <p>担保费</p>
     */
    public void setGuaranteeFee(BigDecimal guaranteeFee) {
        this.guaranteeFee = guaranteeFee;
    }

    /**
     * <p>其他费用</p>
     */
    public BigDecimal getTermFee() {
        return termFee;
    }

    /**
     * <p>其他费用</p>
     */
    public void setTermFee(BigDecimal termFee) {
        this.termFee = termFee;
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
     * <p>还清期数</p>
     */
    public Integer getPaidOutTermNo() {
        return paidOutTermNo;
    }

    /**
     * <p>还清期数</p>
     */
    public void setPaidOutTermNo(Integer paidOutTermNo) {
        this.paidOutTermNo = paidOutTermNo;
    }

    /**
     * <p>未结转本金</p>
     */
    public BigDecimal getXfrOutPrin() {
        return xfrOutPrin;
    }

    /**
     * <p>未结转本金</p>
     */
    public void setXfrOutPrin(BigDecimal xfrOutPrin) {
        this.xfrOutPrin = xfrOutPrin;
    }

    /**
     * <p>结息日</p>
     */
    public Integer getCycleDay() {
        return cycleDay;
    }

    /**
     * <p>结息日</p>
     */
    public void setCycleDay(Integer cycleDay) {
        this.cycleDay = cycleDay;
    }

    /**
     * <p>周期间隔</p>
     */
    public Integer getCycleInterval() {
        return cycleInterval;
    }

    /**
     * <p>周期间隔</p>
     */
    public void setCycleInterval(Integer cycleInterval) {
        this.cycleInterval = cycleInterval;
    }

    /**
     * <p>下个结息日期</p>
     */
    public Date getNextCycleDate() {
        return nextCycleDate;
    }

    /**
     * <p>下个结息日期</p>
     */
    public void setNextCycleDate(Date nextCycleDate) {
        this.nextCycleDate = nextCycleDate;
    }

    /**
     * <p>约定还款日期</p>
     */
    public Date getDdDate() {
        return ddDate;
    }

    /**
     * <p>约定还款日期</p>
     */
    public void setDdDate(Date ddDate) {
        this.ddDate = ddDate;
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
     * <p>逾期日期</p>
     */
    public Date getOverDueDate() {
        return overDueDate;
    }

    /**
     * <p>逾期日期</p>
     */
    public void setOverDueDate(Date overDueDate) {
        this.overDueDate = overDueDate;
    }

    /**
     * <p>逾期期数</p>
     */
    public Integer getOverDueTerm() {
        return overDueTerm;
    }

    /**
     * <p>逾期期数</p>
     */
    public void setOverDueTerm(Integer overDueTerm) {
        this.overDueTerm = overDueTerm;
    }

    /**
     * <p>逾期本金</p>
     */
    public BigDecimal getOverDuePrin() {
        return overDuePrin;
    }

    /**
     * <p>逾期本金</p>
     */
    public void setOverDuePrin(BigDecimal overDuePrin) {
        this.overDuePrin = overDuePrin;
    }

    /**
     * <p>逾期利息</p>
     */
    public BigDecimal getOverDueInt() {
        return overDueInt;
    }

    /**
     * <p>逾期利息</p>
     */
    public void setOverDueInt(BigDecimal overDueInt) {
        this.overDueInt = overDueInt;
    }

    /**
     * <p>逾期罚息</p>
     */
    public BigDecimal getOverDuePen() {
        return overDuePen;
    }

    /**
     * <p>逾期罚息</p>
     */
    public void setOverDuePen(BigDecimal overDuePen) {
        this.overDuePen = overDuePen;
    }

    /**
     * <p>逾期复利</p>
     */
    public BigDecimal getOverDueComp() {
        return overDueComp;
    }

    /**
     * <p>逾期复利</p>
     */
    public void setOverDueComp(BigDecimal overDueComp) {
        this.overDueComp = overDueComp;
    }

    /**
     * <p>逾期罚金</p>
     */
    public BigDecimal getOverDueMulctFee() {
        return overDueMulctFee;
    }

    /**
     * <p>逾期罚金</p>
     */
    public void setOverDueMulctFee(BigDecimal overDueMulctFee) {
        this.overDueMulctFee = overDueMulctFee;
    }

    /**
     * <p>逾期滞纳金</p>
     */
    public BigDecimal getOverDueLateFee() {
        return overDueLateFee;
    }

    /**
     * <p>逾期滞纳金</p>
     */
    public void setOverDueLateFee(BigDecimal overDueLateFee) {
        this.overDueLateFee = overDueLateFee;
    }

    /**
     * <p>逾期手续费</p>
     */
    public BigDecimal getOverDueTxnFee() {
        return overDueTxnFee;
    }

    /**
     * <p>逾期手续费</p>
     */
    public void setOverDueTxnFee(BigDecimal overDueTxnFee) {
        this.overDueTxnFee = overDueTxnFee;
    }

    /**
     * <p>逾期贷款服务费</p>
     */
    public BigDecimal getOverDueLoanServFee() {
        return overDueLoanServFee;
    }

    /**
     * <p>逾期贷款服务费</p>
     */
    public void setOverDueLoanServFee(BigDecimal overDueLoanServFee) {
        this.overDueLoanServFee = overDueLoanServFee;
    }

    /**
     * <p>逾期分期服务费</p>
     */
    public BigDecimal getOverDueTermServFee() {
        return overDueTermServFee;
    }

    /**
     * <p>逾期分期服务费</p>
     */
    public void setOverDueTermServFee(BigDecimal overDueTermServFee) {
        this.overDueTermServFee = overDueTermServFee;
    }

    /**
     * <p>逾期担保费</p>
     */
    public BigDecimal getOverDueGuaranteeFee() {
        return overDueGuaranteeFee;
    }

    /**
     * <p>逾期担保费</p>
     */
    public void setOverDueGuaranteeFee(BigDecimal overDueGuaranteeFee) {
        this.overDueGuaranteeFee = overDueGuaranteeFee;
    }

    /**
     * <p>逾期其他费用</p>
     */
    public BigDecimal getOverDueFee() {
        return overDueFee;
    }

    /**
     * <p>逾期其他费用</p>
     */
    public void setOverDueFee(BigDecimal overDueFee) {
        this.overDueFee = overDueFee;
    }

    /**
     * <p>逾期金额</p>
     */
    public BigDecimal getOverDueAmt() {
        return overDueAmt;
    }

    /**
     * <p>逾期金额</p>
     */
    public void setOverDueAmt(BigDecimal overDueAmt) {
        this.overDueAmt = overDueAmt;
    }

    /**
     * <p>当期已还金额</p>
     */
    public BigDecimal getCtdPaidAmt() {
        return ctdPaidAmt;
    }

    /**
     * <p>当期已还金额</p>
     */
    public void setCtdPaidAmt(BigDecimal ctdPaidAmt) {
        this.ctdPaidAmt = ctdPaidAmt;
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
     * <p>贷款状态</p>
     */
    public LoanStatus getLoanStatus() {
        return loanStatus;
    }

    /**
     * <p>贷款状态</p>
     */
    public void setLoanStatus(LoanStatus loanStatus) {
        this.loanStatus = loanStatus;
    }

    /**
     * <p>贷款状态历史</p>
     */
    public String getLoanStatusHst() {
        return loanStatusHst;
    }

    /**
     * <p>贷款状态历史</p>
     */
    public void setLoanStatusHst(String loanStatusHst) {
        this.loanStatusHst = loanStatusHst;
    }

    /**
     * <p>五级分类</p>
     */
    public FiveTier getFiveTier() {
        return fiveTier;
    }

    /**
     * <p>五级分类</p>
     */
    public void setFiveTier(FiveTier fiveTier) {
        this.fiveTier = fiveTier;
    }

    /**
     * <p>自动五级分类</p>
     */
    public FiveTier getFiveTierAuto() {
        return fiveTierAuto;
    }

    /**
     * <p>自动五级分类</p>
     */
    public void setFiveTierAuto(FiveTier fiveTierAuto) {
        this.fiveTierAuto = fiveTierAuto;
    }

    /**
     * <p>人工五级分类</p>
     */
    public FiveTier getFiveTierManual() {
        return fiveTierManual;
    }

    /**
     * <p>人工五级分类</p>
     */
    public void setFiveTierManual(FiveTier fiveTierManual) {
        this.fiveTierManual = fiveTierManual;
    }

    /**
     * <p>锁定码</p>
     */
    public String getBlockCode() {
        return blockCode;
    }

    /**
     * <p>锁定码</p>
     */
    public void setBlockCode(String blockCode) {
        this.blockCode = blockCode;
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
     * <p>上个账龄</p>
     */
    public String getAgeCdLast() {
        return ageCdLast;
    }

    /**
     * <p>上个账龄</p>
     */
    public void setAgeCdLast(String ageCdLast) {
        this.ageCdLast = ageCdLast;
    }

    /**
     * <p>最大账龄</p>
     */
    public String getAgeCdMax() {
        return ageCdMax;
    }

    /**
     * <p>最大账龄</p>
     */
    public void setAgeCdMax(String ageCdMax) {
        this.ageCdMax = ageCdMax;
    }

    /**
     * <p>账龄历史</p>
     */
    public String getAgeCdHst() {
        return ageCdHst;
    }

    /**
     * <p>账龄历史</p>
     */
    public void setAgeCdHst(String ageCdHst) {
        this.ageCdHst = ageCdHst;
    }

    /**
     * <p>账龄提升方式</p>
     */
    public AgingType getAgingType() {
        return agingType;
    }

    /**
     * <p>账龄提升方式</p>
     */
    public void setAgingType(AgingType agingType) {
        this.agingType = agingType;
    }

    /**
     * <p>下个账龄提升日期</p>
     */
    public Date getNextAgingDate() {
        return nextAgingDate;
    }

    /**
     * <p>下个账龄提升日期</p>
     */
    public void setNextAgingDate(Date nextAgingDate) {
        this.nextAgingDate = nextAgingDate;
    }

    /**
     * <p>上个结息日</p>
     */
    public Date getLastCycleDate() {
        return lastCycleDate;
    }

    /**
     * <p>上个结息日</p>
     */
    public void setLastCycleDate(Date lastCycleDate) {
        this.lastCycleDate = lastCycleDate;
    }

    /**
     * <p>上个约定还款金额</p>
     */
    public BigDecimal getLastDdAmt() {
        return lastDdAmt;
    }

    /**
     * <p>上个约定还款金额</p>
     */
    public void setLastDdAmt(BigDecimal lastDdAmt) {
        this.lastDdAmt = lastDdAmt;
    }

    /**
     * <p>上个约定还款日期</p>
     */
    public Date getLastDdDate() {
        return lastDdDate;
    }

    /**
     * <p>上个约定还款日期</p>
     */
    public void setLastDdDate(Date lastDdDate) {
        this.lastDdDate = lastDdDate;
    }

    /**
     * <p>上个账龄提升日期</p>
     */
    public Date getLastAgingDate() {
        return lastAgingDate;
    }

    /**
     * <p>上个账龄提升日期</p>
     */
    public void setLastAgingDate(Date lastAgingDate) {
        this.lastAgingDate = lastAgingDate;
    }

    /**
     * <p>上个计提日期</p>
     */
    public Date getLastAcctingDate() {
        return lastAcctingDate;
    }

    /**
     * <p>上个计提日期</p>
     */
    public void setLastAcctingDate(Date lastAcctingDate) {
        this.lastAcctingDate = lastAcctingDate;
    }

    /**
     * <p>上个行动类型</p>
     */
    public LoanAction getLastLoanAction() {
        return lastLoanAction;
    }

    /**
     * <p>上个行动类型</p>
     */
    public void setLastLoanAction(LoanAction lastLoanAction) {
        this.lastLoanAction = lastLoanAction;
    }

    /**
     * <p>上个行动日期</p>
     */
    public Date getLastActionDate() {
        return lastActionDate;
    }

    /**
     * <p>上个行动日期</p>
     */
    public void setLastActionDate(Date lastActionDate) {
        this.lastActionDate = lastActionDate;
    }

    /**
     * <p>贷款行动历史</p>
     */
    public String getLoanActionHst() {
        return loanActionHst;
    }

    /**
     * <p>贷款行动历史</p>
     */
    public void setLoanActionHst(String loanActionHst) {
        this.loanActionHst = loanActionHst;
    }

    /**
     * <p>上次还款日期</p>
     */
    public Date getLastRepayDate() {
        return lastRepayDate;
    }

    /**
     * <p>上次还款日期</p>
     */
    public void setLastRepayDate(Date lastRepayDate) {
        this.lastRepayDate = lastRepayDate;
    }

    /**
     * <p>36个月还款状态</p>
     */
    public String getRepayHst() {
        return repayHst;
    }

    /**
     * <p>36个月还款状态</p>
     */
    public void setRepayHst(String repayHst) {
        this.repayHst = repayHst;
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
     * <p>到期日期</p>
     */
    public Date getExpireDate() {
        return expireDate;
    }

    /**
     * <p>到期日期</p>
     */
    public void setExpireDate(Date expireDate) {
        this.expireDate = expireDate;
    }

    /**
     * <p>初始到期日期</p>
     */
    public Date getInitExpireDate() {
        return initExpireDate;
    }

    /**
     * <p>初始到期日期</p>
     */
    public void setInitExpireDate(Date initExpireDate) {
        this.initExpireDate = initExpireDate;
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
     * <p>代偿日期</p>
     */
    public Date getCompenDate() {
        return compenDate;
    }

    /**
     * <p>代偿日期</p>
     */
    public void setCompenDate(Date compenDate) {
        this.compenDate = compenDate;
    }

    /**
     * <p>理赔日期</p>
     */
    public Date getClaimDate() {
        return claimDate;
    }

    /**
     * <p>理赔日期</p>
     */
    public void setClaimDate(Date claimDate) {
        this.claimDate = claimDate;
    }

    /**
     * <p>终止日期</p>
     */
    public Date getTerminateDate() {
        return terminateDate;
    }

    /**
     * <p>终止日期</p>
     */
    public void setTerminateDate(Date terminateDate) {
        this.terminateDate = terminateDate;
    }

    /**
     * <p>终止原因</p>
     */
    public TerminateReason getTerminateReason() {
        return terminateReason;
    }

    /**
     * <p>终止原因</p>
     */
    public void setTerminateReason(TerminateReason terminateReason) {
        this.terminateReason = terminateReason;
    }

    /**
     * <p>提前结清本金</p>
     */
    public BigDecimal getAdvRepayPrin() {
        return advRepayPrin;
    }

    /**
     * <p>提前结清本金</p>
     */
    public void setAdvRepayPrin(BigDecimal advRepayPrin) {
        this.advRepayPrin = advRepayPrin;
    }

    /**
     * <p>退货金额</p>
     */
    public BigDecimal getReturnAmt() {
        return returnAmt;
    }

    /**
     * <p>退货金额</p>
     */
    public void setReturnAmt(BigDecimal returnAmt) {
        this.returnAmt = returnAmt;
    }

    /**
     * <p>退货笔数</p>
     */
    public Integer getReturnCnt() {
        return returnCnt;
    }

    /**
     * <p>退货笔数</p>
     */
    public void setReturnCnt(Integer returnCnt) {
        this.returnCnt = returnCnt;
    }

    /**
     * <p>入催原因</p>
     */
    public CollectionReason getCollectReason() {
        return collectReason;
    }

    /**
     * <p>入催原因</p>
     */
    public void setCollectReason(CollectionReason collectReason) {
        this.collectReason = collectReason;
    }

    /**
     * <p>入催日期</p>
     */
    public Date getCollectBegDate() {
        return collectBegDate;
    }

    /**
     * <p>入催日期</p>
     */
    public void setCollectBegDate(Date collectBegDate) {
        this.collectBegDate = collectBegDate;
    }

    /**
     * <p>出催日期</p>
     */
    public Date getCollectEndDate() {
        return collectEndDate;
    }

    /**
     * <p>出催日期</p>
     */
    public void setCollectEndDate(Date collectEndDate) {
        this.collectEndDate = collectEndDate;
    }

    /**
     * <p>入催次数</p>
     */
    public Integer getCollectCnt() {
        return collectCnt;
    }

    /**
     * <p>入催次数</p>
     */
    public void setCollectCnt(Integer collectCnt) {
        this.collectCnt = collectCnt;
    }

    /**
     * <p>分支机构</p>
     */
    public String getOwningBranch() {
        return owningBranch;
    }

    /**
     * <p>分支机构</p>
     */
    public void setOwningBranch(String owningBranch) {
        this.owningBranch = owningBranch;
    }

    /**
     * <p>分支机构名称</p>
     */
    public String getOwningBranchName() {
        return owningBranchName;
    }

    /**
     * <p>分支机构名称</p>
     */
    public void setOwningBranchName(String owningBranchName) {
        this.owningBranchName = owningBranchName;
    }

    /**
     * <p>分支机构路径</p>
     */
    public String getOwningBranchPath() {
        return owningBranchPath;
    }

    /**
     * <p>分支机构路径</p>
     */
    public void setOwningBranchPath(String owningBranchPath) {
        this.owningBranchPath = owningBranchPath;
    }

    /**
     * <p>结息日本年修改次数</p>
     */
    public Integer getCycleChangeCnt() {
        return cycleChangeCnt;
    }

    /**
     * <p>结息日本年修改次数</p>
     */
    public void setCycleChangeCnt(Integer cycleChangeCnt) {
        this.cycleChangeCnt = cycleChangeCnt;
    }

    /**
     * <p>基准利率单位</p>
     */
    public RatePeriod getIntRatePeriod() {
        return intRatePeriod;
    }

    /**
     * <p>基准利率单位</p>
     */
    public void setIntRatePeriod(RatePeriod intRatePeriod) {
        this.intRatePeriod = intRatePeriod;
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
     * <p>罚息计息基数</p>
     */
    public BucketRadix getPenRadix() {
        return penRadix;
    }

    /**
     * <p>罚息计息基数</p>
     */
    public void setPenRadix(BucketRadix penRadix) {
        this.penRadix = penRadix;
    }

    /**
     * <p>罚息利率单位</p>
     */
    public RatePeriod getPenRatePeriod() {
        return penRatePeriod;
    }

    /**
     * <p>罚息利率单位</p>
     */
    public void setPenRatePeriod(RatePeriod penRatePeriod) {
        this.penRatePeriod = penRatePeriod;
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
     * <p>罚息升档日期</p>
     */
    public Date getPenUpDate() {
        return penUpDate;
    }

    /**
     * <p>罚息升档日期</p>
     */
    public void setPenUpDate(Date penUpDate) {
        this.penUpDate = penUpDate;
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
     * <p>复利利率单位</p>
     */
    public RatePeriod getCompRatePeriod() {
        return compRatePeriod;
    }

    /**
     * <p>复利利率单位</p>
     */
    public void setCompRatePeriod(RatePeriod compRatePeriod) {
        this.compRatePeriod = compRatePeriod;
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
     * <p>贷款用途</p>
     */
    public String getPurpose() {
        return purpose;
    }

    /**
     * <p>贷款用途</p>
     */
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    /**
     * <p>渠道协作方</p>
     */
    public String getAgentPartnerCd() {
        return agentPartnerCd;
    }

    /**
     * <p>渠道协作方</p>
     */
    public void setAgentPartnerCd(String agentPartnerCd) {
        this.agentPartnerCd = agentPartnerCd;
    }

    /**
     * <p>保障服务方</p>
     */
    public String getGuarPartnerCd() {
        return guarPartnerCd;
    }

    /**
     * <p>保障服务方</p>
     */
    public void setGuarPartnerCd(String guarPartnerCd) {
        this.guarPartnerCd = guarPartnerCd;
    }

    /**
     * <p>代偿方类型</p>
     */
    public PartnerType getCompenPartnerType() {
        return compenPartnerType;
    }

    /**
     * <p>代偿方类型</p>
     */
    public void setCompenPartnerType(PartnerType compenPartnerType) {
        this.compenPartnerType = compenPartnerType;
    }

    /**
     * <p>担保单据号</p>
     */
    public String getGuarNo() {
        return guarNo;
    }

    /**
     * <p>担保单据号</p>
     */
    public void setGuarNo(String guarNo) {
        this.guarNo = guarNo;
    }

    /**
     * <p>是否联合贷款</p>
     */
    public Indicator getIsJointLoan() {
        return isJointLoan;
    }

    /**
     * <p>是否联合贷款</p>
     */
    public void setIsJointLoan(Indicator isJointLoan) {
        this.isJointLoan = isJointLoan;
    }

    /**
     * <p>非应计状态</p>
     */
    public UnmemoStatus getUnmemoStatus() {
        return unmemoStatus;
    }

    /**
     * <p>非应计状态</p>
     */
    public void setUnmemoStatus(UnmemoStatus unmemoStatus) {
        this.unmemoStatus = unmemoStatus;
    }

    /**
     * <p>溢缴款</p>
     */
    public BigDecimal getDepositBal() {
        return depositBal;
    }

    /**
     * <p>溢缴款</p>
     */
    public void setDepositBal(BigDecimal depositBal) {
        this.depositBal = depositBal;
    }

    /**
     * <p>资金方</p>
     */
    public String getBank() {
        return bank;
    }

    /**
     * <p>资金方</p>
     */
    public void setBank(String bank) {
        this.bank = bank;
    }

    /**
     * <p>资产</p>
     */
    public String getAssetId() {
        return assetId;
    }

    /**
     * <p>资产</p>
     */
    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    /**
     * <p>放款机构</p>
     */
    public String getLendFundId() {
        return lendFundId;
    }

    /**
     * <p>放款机构</p>
     */
    public void setLendFundId(String lendFundId) {
        this.lendFundId = lendFundId;
    }

    /**
     * <p>当次实际退款金额</p>
     */
    public BigDecimal getCurrRefundAmt() {
        return currRefundAmt;
    }

    /**
     * <p>当次实际退款金额</p>
     */
    public void setCurrRefundAmt(BigDecimal currRefundAmt) {
        this.currRefundAmt = currRefundAmt;
    }

    /**
     * <p>累计应退款金额</p>
     */
    public BigDecimal getSchRefundAmt() {
        return schRefundAmt;
    }

    /**
     * <p>累计应退款金额</p>
     */
    public void setSchRefundAmt(BigDecimal schRefundAmt) {
        this.schRefundAmt = schRefundAmt;
    }

    /**
     * <p>累计实退金额</p>
     */
    public BigDecimal getTotRefundAmt() {
        return totRefundAmt;
    }

    /**
     * <p>累计实退金额</p>
     */
    public void setTotRefundAmt(BigDecimal totRefundAmt) {
        this.totRefundAmt = totRefundAmt;
    }

    /**
     * <p>累计补偿退款金额</p>
     */
    public BigDecimal getTotCompensateRefund() {
        return totCompensateRefund;
    }

    /**
     * <p>累计补偿退款金额</p>
     */
    public void setTotCompensateRefund(BigDecimal totCompensateRefund) {
        this.totCompensateRefund = totCompensateRefund;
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
     * <p>资金方成本利率</p>
     */
    public BigDecimal getFundCostIntRate() {
        return fundCostIntRate;
    }

    /**
     * <p>资金方成本利率</p>
     */
    public void setFundCostIntRate(BigDecimal fundCostIntRate) {
        this.fundCostIntRate = fundCostIntRate;
    }

    /**
     * <p>资金方靠档利率</p>
     */
    public BigDecimal getFundDepIntRate() {
        return fundDepIntRate;
    }

    /**
     * <p>资金方靠档利率</p>
     */
    public void setFundDepIntRate(BigDecimal fundDepIntRate) {
        this.fundDepIntRate = fundDepIntRate;
    }

    /**
     * <p>日终逾期阶段</p>
     */
    public String getCutOverDueStage() {
        return cutOverDueStage;
    }

    /**
     * <p>日终逾期阶段</p>
     */
    public void setCutOverDueStage(String cutOverDueStage) {
        this.cutOverDueStage = cutOverDueStage;
    }

    /**
     * <p>借款卡ID</p>
     */
    public String getBankCardId() {
        return bankCardId;
    }

    /**
     * <p>借款卡ID</p>
     */
    public void setBankCardId(String bankCardId) {
        this.bankCardId = bankCardId;
    }

    /**
     * <p>业务类型</p>
     */
    public String getBusinessType() {
        return businessType;
    }

    /**
     * <p>业务类型</p>
     */
    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    /**
     * <p>客户风险定价</p>
     */
    public BigDecimal getRiskIntRate() {
        return riskIntRate;
    }

    /**
     * <p>客户风险定价</p>
     */
    public void setRiskIntRate(BigDecimal riskIntRate) {
        this.riskIntRate = riskIntRate;
    }

    /**
     * <p>对客订单编号</p>
     */
    public String getCusOrderNo() {
        return cusOrderNo;
    }

    /**
     * <p>对客订单编号</p>
     */
    public void setCusOrderNo(String cusOrderNo) {
        this.cusOrderNo = cusOrderNo;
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
     * <p>外部订单类型</p>
     */
    public String getExtOrderType() {
        return extOrderType;
    }

    /**
     * <p>外部订单类型</p>
     */
    public void setExtOrderType(String extOrderType) {
        this.extOrderType = extOrderType;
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
     * <p>优惠券信息</p>
     */
    public String getCoupInfo() {
        return coupInfo;
    }

    /**
     * <p>优惠券信息</p>
     */
    public void setCoupInfo(String coupInfo) {
        this.coupInfo = coupInfo;
    }

    /**
     * <p>提前结清减免金额</p>
     */
    public BigDecimal getSettWavAmt() {
        return settWavAmt;
    }

    /**
     * <p>提前结清减免金额</p>
     */
    public void setSettWavAmt(BigDecimal settWavAmt) {
        this.settWavAmt = settWavAmt;
    }

    /**
     * <p>全部退货标识</p>
     */
    public String getFullRefundInd() {
        return fullRefundInd;
    }

    /**
     * <p>全部退货标识</p>
     */
    public void setFullRefundInd(String fullRefundInd) {
        this.fullRefundInd = fullRefundInd;
    }

    /**
     * <p>渠道</p>
     */
    public String getChannel() {
        return channel;
    }

    /**
     * <p>渠道</p>
     */
    public void setChannel(String channel) {
        this.channel = channel;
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
     * <p>分期归档表名，未归档时为空</p>
     * <p>分期归档表名，未归档时为空</p>
     */
    public String getArchTable() {
        return archTable;
    }

    /**
     * <p>分期归档表名，未归档时为空</p>
     * <p>分期归档表名，未归档时为空</p>
     */
    public void setArchTable(String archTable) {
        this.archTable = archTable;
    }

    /**
     * <p>日切标示</p>
     */
    public String getCutDayTag() {
        return cutDayTag;
    }

    /**
     * <p>日切标示</p>
     */
    public void setCutDayTag(String cutDayTag) {
        this.cutDayTag = cutDayTag;
    }

    /**
     * <p>最近一次结息时间</p>
     * <p>最近一次结息时间</p>
     */
    public Date getLastSettleDate() {
        return lastSettleDate;
    }

    /**
     * <p>最近一次结息时间</p>
     * <p>最近一次结息时间</p>
     */
    public void setLastSettleDate(Date lastSettleDate) {
        this.lastSettleDate = lastSettleDate;
    }

    /**
     * <p>上次结息后还利息</p>
     * <p>上次结息后还利息</p>
     */
    public Integer getLastSettlePaidInt() {
        return lastSettlePaidInt;
    }

    /**
     * <p>上次结息后还利息</p>
     * <p>上次结息后还利息</p>
     */
    public void setLastSettlePaidInt(Integer lastSettlePaidInt) {
        this.lastSettlePaidInt = lastSettlePaidInt;
    }

    /**
     * <p>上次结息后还担保费</p>
     * <p>上次结息后还担保费</p>
     */
    public Integer getLastSettlePaidGuarFee() {
        return lastSettlePaidGuarFee;
    }

    /**
     * <p>上次结息后还担保费</p>
     * <p>上次结息后还担保费</p>
     */
    public void setLastSettlePaidGuarFee(Integer lastSettlePaidGuarFee) {
        this.lastSettlePaidGuarFee = lastSettlePaidGuarFee;
    }

    /**
     * <p>子成分字段类型</p>
     * <p>子成分字段类型</p>
     */
    public String getSubComponentType() {
        return subComponentType;
    }

    /**
     * <p>子成分字段类型</p>
     * <p>子成分字段类型</p>
     */
    public void setSubComponentType(String subComponentType) {
        this.subComponentType = subComponentType;
    }

    /**
     * <p>外部风险机构</p>
     * <p>外部风险机构</p>
     */
    public String getOuterRiskCode() {
        return outerRiskCode;
    }

    /**
     * <p>外部风险机构</p>
     * <p>外部风险机构</p>
     */
    public void setOuterRiskCode(String outerRiskCode) {
        this.outerRiskCode = outerRiskCode;
    }

    /**
     * <p>合作主体</p>
     * <p>合作主体</p>
     */
    public String getCollaborativeEntity() {
        return collaborativeEntity;
    }

    /**
     * <p>合作主体</p>
     * <p>合作主体</p>
     */
    public void setCollaborativeEntity(String collaborativeEntity) {
        this.collaborativeEntity = collaborativeEntity;
    }

    /**
     * <p>资产管理咨询费</p>
     * <p>资产管理咨询费</p>
     */
    public BigDecimal getAmcFee() {
        return amcFee;
    }

    /**
     * <p>资产管理咨询费</p>
     * <p>资产管理咨询费</p>
     */
    public void setAmcFee(BigDecimal amcFee) {
        this.amcFee = amcFee;
    }

    /**
     * <p>逾期资产管理咨询费</p>
     * <p>逾期资产管理咨询费</p>
     */
    public BigDecimal getOverDueAmcFee() {
        return overDueAmcFee;
    }

    /**
     * <p>逾期资产管理咨询费</p>
     * <p>逾期资产管理咨询费</p>
     */
    public void setOverDueAmcFee(BigDecimal overDueAmcFee) {
        this.overDueAmcFee = overDueAmcFee;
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
     * <p>是否AMC放款</p>
     * <p>是否AMC放款：Y（是），N（否）</p>
     */
    public String getWhetherAmc() {
        return whetherAmc;
    }

    /**
     * <p>是否AMC放款</p>
     * <p>是否AMC放款：Y（是），N（否）</p>
     */
    public void setWhetherAmc(String whetherAmc) {
        this.whetherAmc = whetherAmc;
    }

    /**
     * <p>AMC主体</p>
     * <p>AMC主体</p>
     */
    public String getAmcCompany() {
        return amcCompany;
    }

    /**
     * <p>AMC主体</p>
     * <p>AMC主体</p>
     */
    public void setAmcCompany(String amcCompany) {
        this.amcCompany = amcCompany;
    }

}