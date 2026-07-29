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
@Table(name = "cls_term_log")
public class ClsTermLogEntity extends BaseEntity {
    @Basic
    @Column(name = "log_union_id", nullable = false, length = 36)
    private String logUnionId;
    @Basic
    @Column(name = "adjust_id", nullable = false, length = 64)
    private String adjustId;
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "term_id", nullable = false, length = 45)
    private String termId;
    @Basic
    @Column(name = "term_no", nullable = false)
    private int termNo;
    @Basic
    @Column(name = "adjust_type", nullable = false, length = 24)
    private String adjustType;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "pre_term_status", nullable = false, length = 1)
    private String preTermStatus;
    @Basic
    @Column(name = "post_term_status", nullable = false, length = 1)
    private String postTermStatus;
    @Basic
    @Column(name = "pre_term_out_account",  length = 1)
    private String preTermOutAccount;
    @Basic
    @Column(name = "post_term_out_account",  length = 1)
    private String postTermOutAccount;
    @Basic
    @Column(name = "pre_term_compensatory", length = 1)
    private String preTermCompensatory;
    @Basic
    @Column(name = "post_term_compensatory",  length = 1)
    private String postTermCompensatory;
    @Basic
    @Column(name = "pre_term_buyback", length = 1)
    private String preTermBuyback;
    @Basic
    @Column(name = "post_term_buyback",  length = 1)
    private String postTermBuyback;
    @Basic
    @Column(name = "repay_scene",  length = 45)
    private String repayScene;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "pmt_due_date", nullable = true)
    private Date pmtDueDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "grace_date", nullable = true)
    private Date graceDate;
    @Basic
    @Column(name = "overdue_days", nullable = true)
    private Integer overdueDays;
    @Basic
    @Column(name = "is_extend", nullable = true, length = 1)
    private String isExtend;
    @Basic
    @Column(name = "post_due_bal", nullable = true, precision = 0)
    private Integer postDueBal;
    @Basic
    @Column(name = "pay_channel", nullable = true, length = 64)
    private String payChannel;
    @Basic
    @Column(name = "tag_type", nullable = true, length = 32)
    private String tagType;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "tag_time", nullable = true)
    private Date tagTime;
    @Basic
    @Column(name = "tag_content", nullable = true)
    @Lob
    private String tagContent;
    @Basic
    @Column(name = "batch_no", nullable = true, length = 200)
    private String batchNo;
    @Basic
    @Column(name = "pre_orig_schd_prin", nullable = true, precision = 0)
    private Integer preOrigSchdPrin;
    @Basic
    @Column(name = "post_orig_schd_prin", nullable = true, precision = 0)
    private Integer postOrigSchdPrin;
    @Basic
    @Column(name = "pre_orig_schd_int", nullable = true, precision = 0)
    private Integer preOrigSchdInt;
    @Basic
    @Column(name = "post_orig_schd_int", nullable = true, precision = 0)
    private Integer postOrigSchdInt;
    @Basic
    @Column(name = "pre_orig_schd_guar_fee", nullable = true, precision = 0)
    private Integer preOrigSchdGuarFee;
    @Basic
    @Column(name = "post_orig_schd_guar_fee", nullable = true, precision = 0)
    private Integer postOrigSchdGuarFee;
    @Basic
    @Column(name = "pre_orig_schd_pen", nullable = true, precision = 0)
    private Integer preOrigSchdPen;
    @Basic
    @Column(name = "post_orig_schd_pen", nullable = true, precision = 0)
    private Integer postOrigSchdPen;
    @Basic
    @Column(name = "pre_orig_schd_comp", nullable = true, precision = 0)
    private Integer preOrigSchdComp;
    @Basic
    @Column(name = "post_orig_schd_comp", nullable = true, precision = 0)
    private Integer postOrigSchdComp;
    @Basic
    @Column(name = "pre_orig_schd_late_fee", nullable = true, precision = 0)
    private Integer preOrigSchdLateFee;
    @Basic
    @Column(name = "post_orig_schd_late_fee", nullable = true, precision = 0)
    private Integer postOrigSchdLateFee;
    @Basic
    @Column(name = "pre_orig_schd_pre_fee", nullable = true, precision = 0)
    private Integer preOrigSchdPreFee;
    @Basic
    @Column(name = "post_orig_schd_pre_fee", nullable = true, precision = 0)
    private Integer postOrigSchdPreFee;
    @Basic
    @Column(name = "pre_paid_prin", nullable = true, precision = 0)
    private Integer prePaidPrin;
    @Basic
    @Column(name = "post_paid_prin", nullable = true, precision = 0)
    private Integer postPaidPrin;
    @Basic
    @Column(name = "pre_paid_int", nullable = true, precision = 0)
    private Integer prePaidInt;
    @Basic
    @Column(name = "post_paid_int", nullable = true, precision = 0)
    private Integer postPaidInt;
    @Basic
    @Column(name = "pre_paid_pen", nullable = true, precision = 0)
    private Integer prePaidPen;
    @Basic
    @Column(name = "post_paid_pen", nullable = true, precision = 0)
    private Integer postPaidPen;
    @Basic
    @Column(name = "pre_paid_comp", nullable = true, precision = 0)
    private Integer prePaidComp;
    @Basic
    @Column(name = "post_paid_comp", nullable = true, precision = 0)
    private Integer postPaidComp;
    @Basic
    @Column(name = "pre_paid_late_fee", nullable = true, precision = 0)
    private Integer prePaidLateFee;
    @Basic
    @Column(name = "post_paid_late_fee", nullable = true, precision = 0)
    private Integer postPaidLateFee;
    @Basic
    @Column(name = "pre_paid_guar_fee", nullable = true, precision = 0)
    private Integer prePaidGuarFee;
    @Basic
    @Column(name = "post_paid_guarantee_fee", nullable = true, precision = 0)
    private Integer postPaidGuaranteeFee;
    @Basic
    @Column(name = "pre_paid_pre_fee", nullable = true, precision = 0)
    private Integer prePaidPreFee;
    @Basic
    @Column(name = "post_paid_pre_fee", nullable = true, precision = 0)
    private Integer postPaidPreFee;
    @Basic
    @Column(name = "pre_schd_total_prin", nullable = true, precision = 0)
    private Integer preSchdTotalPrin;
    @Basic
    @Column(name = "post_schd_total_prin", nullable = true, precision = 0)
    private Integer postSchdTotalPrin;
    @Basic
    @Column(name = "pre_schd_total_int", nullable = true, precision = 0)
    private Integer preSchdTotalInt;
    @Basic
    @Column(name = "post_schd_total_int", nullable = true, precision = 0)
    private Integer postSchdTotalInt;
    @Basic
    @Column(name = "pre_schd_total_guar_fee", nullable = true, precision = 0)
    private Integer preSchdTotalGuarFee;
    @Basic
    @Column(name = "post_schd_total_guar_fee", nullable = true, precision = 0)
    private Integer postSchdTotalGuarFee;
    @Basic
    @Column(name = "pre_schd_total_pen", nullable = true, precision = 0)
    private Integer preSchdTotalPen;
    @Basic
    @Column(name = "post_schd_total_pen", nullable = true, precision = 0)
    private Integer postSchdTotalPen;
    @Basic
    @Column(name = "pre_schd_total_comp", nullable = true, precision = 0)
    private Integer preSchdTotalComp;
    @Basic
    @Column(name = "post_schd_total_comp", nullable = true, precision = 0)
    private Integer postSchdTotalComp;
    @Basic
    @Column(name = "pre_schd_total_late_fee", nullable = true, precision = 0)
    private Integer preSchdTotalLateFee;
    @Basic
    @Column(name = "post_schd_total_late_fee", nullable = true, precision = 0)
    private Integer postSchdTotalLateFee;
    @Basic
    @Column(name = "pre_schd_total_pre_fee", nullable = true, precision = 0)
    private Integer preSchdTotalPreFee;
    @Basic
    @Column(name = "post_schd_total_pre_fee", nullable = true, precision = 0)
    private Integer postSchdTotalPreFee;
    @Basic
    @Column(name = "pre_unpaid_prin", nullable = true, precision = 0)
    private Integer preUnpaidPrin;
    @Basic
    @Column(name = "post_unpaid_prin", nullable = true, precision = 0)
    private Integer postUnpaidPrin;
    @Basic
    @Column(name = "pre_unpaid_int", nullable = true, precision = 0)
    private Integer preUnpaidInt;
    @Basic
    @Column(name = "post_unpaid_int", nullable = true, precision = 0)
    private Integer postUnpaidInt;
    @Basic
    @Column(name = "pre_unpaid_guar_fee", nullable = true, precision = 0)
    private Integer preUnpaidGuarFee;
    @Basic
    @Column(name = "post_unpaid_guar_fee", nullable = true, precision = 0)
    private Integer postUnpaidGuarFee;
    @Basic
    @Column(name = "pre_unpaid_pen", nullable = true, precision = 0)
    private Integer preUnpaidPen;
    @Basic
    @Column(name = "post_unpaid_pen", nullable = true, precision = 0)
    private Integer postUnpaidPen;
    @Basic
    @Column(name = "pre_unpaid_comp", nullable = true, precision = 0)
    private Integer preUnpaidComp;
    @Basic
    @Column(name = "post_unpaid_comp", nullable = true, precision = 0)
    private Integer postUnpaidComp;
    @Basic
    @Column(name = "pre_unpaid_late_fee", nullable = true, precision = 0)
    private Integer preUnpaidLateFee;
    @Basic
    @Column(name = "post_unpaid_late_fee", nullable = true, precision = 0)
    private Integer postUnpaidLateFee;
    @Basic
    @Column(name = "pre_unpaid_pre_fee", nullable = true, precision = 0)
    private Integer preUnpaidPreFee;
    @Basic
    @Column(name = "post_unpaid_pre_fee", nullable = true, precision = 0)
    private Integer postUnpaidPreFee;
    @Basic
    @Column(name = "pre_pre_fee", nullable = true, precision = 0)
    private Integer prePreFee;
    @Basic
    @Column(name = "post_pre_fee", nullable = true, precision = 0)
    private Integer postPreFee;
    @Basic
    @Column(name = "adjust_coupon_fee_reverse", nullable = true, precision = 0)
    private Integer adjustCouponFeeReverse;
    @Basic
    @Column(name = "adjust_coupon_warranty_fee_reverse", nullable = true, precision = 0)
    private Integer adjustCouponWarrantyFeeReverse;
    @Basic
    @Column(name = "pre_overdue_status", nullable = true, length = 32)
    private String preOverdueStatus;
    @Basic
    @Column(name = "post_overdue_status", nullable = true, length = 32)
    private String postOverdueStatus;
    @Basic
    @Column(name = "term_repay_amt", nullable = true, precision = 0)
    private Integer termRepayAmt;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "trans_time", nullable = true)
    private Date transTime;
    @Basic
    @Column(name = "orig_schd_prin_adjust", nullable = true, precision = 0)
    private Integer origSchdPrinAdjust;
    @Basic
    @Column(name = "orig_schd_int_adjust", nullable = true, precision = 0)
    private Integer origSchdIntAdjust;
    @Basic
    @Column(name = "orig_schd_guar_fee_adjust", nullable = true, precision = 0)
    private Integer origSchdGuarFeeAdjust;
    @Basic
    @Column(name = "orig_schd_pen_adjust", nullable = true, precision = 0)
    private Integer origSchdPenAdjust;
    @Basic
    @Column(name = "orig_schd_comp_adjust", nullable = true, precision = 0)
    private Integer origSchdCompAdjust;
    @Basic
    @Column(name = "orig_schd_late_fee_adjust", nullable = true, precision = 0)
    private Integer origSchdLateFeeAdjust;
    @Basic
    @Column(name = "orig_schd_pre_fee_adjust", nullable = true, precision = 0)
    private Integer origSchdPreFeeAdjust;
    @Basic
    @Column(name = "schd_total_prin_adjust", nullable = true, precision = 0)
    private Integer schdTotalPrinAdjust;
    @Basic
    @Column(name = "schd_total_int_adjust", nullable = true, precision = 0)
    private Integer schdTotalIntAdjust;
    @Basic
    @Column(name = "schd_total_guar_fee_adjust", nullable = true, precision = 0)
    private Integer schdTotalGuarFeeAdjust;
    @Basic
    @Column(name = "schd_total_pen_adjust", nullable = true, precision = 0)
    private Integer schdTotalPenAdjust;
    @Basic
    @Column(name = "schd_total_comp_adjust", nullable = true, precision = 0)
    private Integer schdTotalCompAdjust;
    @Basic
    @Column(name = "schd_total_late_fee_adjust", nullable = true, precision = 0)
    private Integer schdTotalLateFeeAdjust;
    @Basic
    @Column(name = "schd_total_pre_fee_adjust", nullable = true, precision = 0)
    private Integer schdTotalPreFeeAdjust;
    @Basic
    @Column(name = "paid_prin_adjust", nullable = true, precision = 0)
    private Integer paidPrinAdjust;
    @Basic
    @Column(name = "paid_int_adjust", nullable = true, precision = 0)
    private Integer paidIntAdjust;
    @Basic
    @Column(name = "paid_guar_fee_adjust", nullable = true, precision = 0)
    private Integer paidGuarFeeAdjust;
    @Basic
    @Column(name = "paid_pen_adjust", nullable = true, precision = 0)
    private Integer paidPenAdjust;
    @Basic
    @Column(name = "paid_comp_adjust", nullable = true, precision = 0)
    private Integer paidCompAdjust;
    @Basic
    @Column(name = "paid_late_fee_adjust", nullable = true, precision = 0)
    private Integer paidLateFeeAdjust;
    @Basic
    @Column(name = "paid_pre_fee_adjust", nullable = true, precision = 0)
    private Integer paidPreFeeAdjust;
    @Basic
    @Column(name = "unpaid_prin_adjust", nullable = true, precision = 0)
    private Integer unpaidPrinAdjust;
    @Basic
    @Column(name = "unpaid_int_adjust", nullable = true, precision = 0)
    private Integer unpaidIntAdjust;
    @Basic
    @Column(name = "unpaid_guar_fee_adjust", nullable = true, precision = 0)
    private Integer unpaidGuarFeeAdjust;
    @Basic
    @Column(name = "unpaid_pen_adjust", nullable = true, precision = 0)
    private Integer unpaidPenAdjust;
    @Basic
    @Column(name = "unpaid_comp_adjust", nullable = true, precision = 0)
    private Integer unpaidCompAdjust;
    @Basic
    @Column(name = "unpaid_late_fee_adjust", nullable = true, precision = 0)
    private Integer unpaidLateFeeAdjust;
    @Basic
    @Column(name = "unpaid_pre_fee_adjust", nullable = true, precision = 0)
    private Integer unpaidPreFeeAdjust;
    @Basic
    @Column(name = "pre_coup_prin", nullable = true, precision = 0)
    private Integer preCoupPrin;
    @Basic
    @Column(name = "post_coup_prin", nullable = true, precision = 0)
    private Integer postCoupPrin;
    @Basic
    @Column(name = "pre_coup_int", nullable = true, precision = 0)
    private Integer preCoupInt;
    @Basic
    @Column(name = "post_coup_int", nullable = true, precision = 0)
    private Integer postCoupInt;
    @Basic
    @Column(name = "pre_coup_guar_fee", nullable = true, precision = 0)
    private Integer preCoupGuarFee;
    @Basic
    @Column(name = "post_coup_guar_fee", nullable = true, precision = 0)
    private Integer postCoupGuarFee;
    @Basic
    @Column(name = "pre_coup_pen", nullable = true, precision = 0)
    private Integer preCoupPen;
    @Basic
    @Column(name = "post_coup_pen", nullable = true, precision = 0)
    private Integer postCoupPen;
    @Basic
    @Column(name = "pre_coup_comp", nullable = true, precision = 0)
    private Integer preCoupComp;
    @Basic
    @Column(name = "post_coup_comp", nullable = true, precision = 0)
    private Integer postCoupComp;
    @Basic
    @Column(name = "pre_coup_late_fee", nullable = true, precision = 0)
    private Integer preCoupLateFee;
    @Basic
    @Column(name = "post_coup_late_fee", nullable = true, precision = 0)
    private Integer postCoupLateFee;
    @Basic
    @Column(name = "pre_coup_pre_fee", nullable = true, precision = 0)
    private Integer preCoupPreFee;
    @Basic
    @Column(name = "post_coup_pre_fee", nullable = true, precision = 0)
    private Integer postCoupPreFee;
    @Basic
    @Column(name = "pre_accting_int", nullable = true, precision = 0)
    private Integer preAcctingInt;
    @Basic
    @Column(name = "post_accting_int", nullable = true, precision = 0)
    private Integer postAcctingInt;
    @Basic
    @Column(name = "coup_prin_adjust", nullable = true, precision = 0)
    private Integer coupPrinAdjust;
    @Basic
    @Column(name = "coup_int_adjust", nullable = true, precision = 0)
    private Integer coupIntAdjust;
    @Basic
    @Column(name = "coup_guar_fee_adjust", nullable = true, precision = 0)
    private Integer coupGuarFeeAdjust;
    @Basic
    @Column(name = "coup_pen_adjust", nullable = true, precision = 0)
    private Integer coupPenAdjust;
    @Basic
    @Column(name = "coup_comp_adjust", nullable = true, precision = 0)
    private Integer coupCompAdjust;
    @Basic
    @Column(name = "coup_late_fee_adjust", nullable = true, precision = 0)
    private Integer coupLateFeeAdjust;
    @Basic
    @Column(name = "coup_pre_fee_adjust", nullable = true, precision = 0)
    private Integer coupPreFeeAdjust;
    @Basic
    @Column(name = "pre_adj_prin", nullable = true, precision = 0)
    private Integer preAdjPrin;
    @Basic
    @Column(name = "post_adj_prin", nullable = true, precision = 0)
    private Integer postAdjPrin;
    @Basic
    @Column(name = "adj_prin_adjust", nullable = true, precision = 0)
    private Integer adjPrinAdjust;
    @Basic
    @Column(name = "pre_adj_int", nullable = true, precision = 0)
    private Integer preAdjInt;
    @Basic
    @Column(name = "post_adj_int", nullable = true, precision = 0)
    private Integer postAdjInt;
    @Basic
    @Column(name = "adj_int_adjust", nullable = true, precision = 0)
    private Integer adjIntAdjust;
    @Basic
    @Column(name = "pre_adj_guar_fee", nullable = true, precision = 0)
    private Integer preAdjGuarFee;
    @Basic
    @Column(name = "post_adj_guar_fee", nullable = true, precision = 0)
    private Integer postAdjGuarFee;
    @Basic
    @Column(name = "adj_guar_fee_adjust", nullable = true, precision = 0)
    private Integer adjGuarFeeAdjust;
    @Basic
    @Column(name = "pre_adj_pen", nullable = true, precision = 0)
    private Integer preAdjPen;
    @Basic
    @Column(name = "post_adj_pen", nullable = true, precision = 0)
    private Integer postAdjPen;
    @Basic
    @Column(name = "adj_pen_adjust", nullable = true, precision = 0)
    private Integer adjPenAdjust;
    @Basic
    @Column(name = "pre_adj_comp", nullable = true, precision = 0)
    private Integer preAdjComp;
    @Basic
    @Column(name = "post_adj_comp", nullable = true, precision = 0)
    private Integer postAdjComp;
    @Basic
    @Column(name = "adj_comp_adjust", nullable = true, precision = 0)
    private Integer adjCompAdjust;
    @Basic
    @Column(name = "pre_adj_late_fee", nullable = true, precision = 0)
    private Integer preAdjLateFee;
    @Basic
    @Column(name = "post_adj_late_fee", nullable = true, precision = 0)
    private Integer postAdjLateFee;
    @Basic
    @Column(name = "adj_late_fee_adjust", nullable = true, precision = 0)
    private Integer adjLateFeeAdjust;
    @Basic
    @Column(name = "pre_adj_pre_fee", nullable = true, precision = 0)
    private Integer preAdjPreFee;
    @Basic
    @Column(name = "post_adj_pre_fee", nullable = true, precision = 0)
    private Integer postAdjPreFee;
    @Basic
    @Column(name = "adj_pre_fee_adjust", nullable = true, precision = 0)
    private Integer adjPreFeeAdjust;
    @Basic
    @Column(name = "pre_refund_prin", nullable = true, precision = 0)
    private Integer preRefundPrin;
    @Basic
    @Column(name = "post_refund_prin", nullable = true, precision = 0)
    private Integer postRefundPrin;
    @Basic
    @Column(name = "refund_prin_adjust", nullable = true, precision = 0)
    private Integer refundPrinAdjust;
    @Basic
    @Column(name = "pre_refund_int", nullable = true, precision = 0)
    private Integer preRefundInt;
    @Basic
    @Column(name = "post_refund_int", nullable = true, precision = 0)
    private Integer postRefundInt;
    @Basic
    @Column(name = "refund_int_adjust", nullable = true, precision = 0)
    private Integer refundIntAdjust;
    @Basic
    @Column(name = "pre_refund_guar_fee", nullable = true, precision = 0)
    private Integer preRefundGuarFee;
    @Basic
    @Column(name = "post_refund_guar_fee", nullable = true, precision = 0)
    private Integer postRefundGuarFee;
    @Basic
    @Column(name = "refund_guar_fee_adjust", nullable = true, precision = 0)
    private Integer refundGuarFeeAdjust;
    @Basic
    @Column(name = "pre_refund_pen", nullable = true, precision = 0)
    private Integer preRefundPen;
    @Basic
    @Column(name = "post_refund_pen", nullable = true, precision = 0)
    private Integer postRefundPen;
    @Basic
    @Column(name = "refund_pen_adjust", nullable = true, precision = 0)
    private Integer refundPenAdjust;
    @Basic
    @Column(name = "pre_refund_comp", nullable = true, precision = 0)
    private Integer preRefundComp;
    @Basic
    @Column(name = "post_refund_comp", nullable = true, precision = 0)
    private Integer postRefundComp;
    @Basic
    @Column(name = "refund_comp_adjust", nullable = true, precision = 0)
    private Integer refundCompAdjust;
    @Basic
    @Column(name = "pre_refund_late_fee", nullable = true, precision = 0)
    private Integer preRefundLateFee;
    @Basic
    @Column(name = "post_refund_late_fee", nullable = true, precision = 0)
    private Integer postRefundLateFee;
    @Basic
    @Column(name = "refund_late_fee_adjust", nullable = true, precision = 0)
    private Integer refundLateFeeAdjust;
    @Basic
    @Column(name = "pre_refund_pre_fee", nullable = true, precision = 0)
    private Integer preRefundPreFee;
    @Basic
    @Column(name = "post_refund_pre_fee", nullable = true, precision = 0)
    private Integer postRefundPreFee;
    @Basic
    @Column(name = "refund_pre_fee_adjust", nullable = true, precision = 0)
    private Integer refundPreFeeAdjust;
    @Basic
    @Column(name = "pre_refund_dep_bal", nullable = true, precision = 0)
    private Integer preRefundDepBal;
    @Basic
    @Column(name = "post_refund_dep_bal", nullable = true, precision = 0)
    private Integer postRefundDepBal;
    @Basic
    @Column(name = "refund_dep_bal_adjust", nullable = true, precision = 0)
    private Integer refundDepBalAdjust;
    @Basic
    @Column(name = "pre_schd_total_rebate_amt", nullable = true)
    private Integer preSchdTotalRebateAmt;
    @Basic
    @Column(name = "post_schd_total_rebate_amt", nullable = true)
    private Integer postSchdTotalRebateAmt;
    @Basic
    @Column(name = "schd_total_rebate_amt_adj", nullable = true)
    private Integer schdTotalRebateAmtAdj;
    @Basic
    @Column(name = "pre_rebated_amt", nullable = true)
    private Integer preRebatedAmt;
    @Basic
    @Column(name = "post_rebated_amt", nullable = true)
    private Integer postRebatedAmt;
    @Basic
    @Column(name = "rebated_amt_adj", nullable = true)
    private Integer rebatedAmtAdj;
    @Basic
    @Column(name = "pre_schd_total_rebate_prin", nullable = true)
    private Integer preSchdTotalRebatePrin;
    @Basic
    @Column(name = "post_schd_total_rebate_prin", nullable = true)
    private Integer postSchdTotalRebatePrin;
    @Basic
    @Column(name = "schd_total_rebate_prin_adj", nullable = true)
    private Integer schdTotalRebatePrinAdj;
    @Basic
    @Column(name = "pre_rebated_prin", nullable = true)
    private Integer preRebatedPrin;
    @Basic
    @Column(name = "post_rebated_prin", nullable = true)
    private Integer postRebatedPrin;
    @Basic
    @Column(name = "rebated_prin_adj", nullable = true)
    private Integer rebatedPrinAdj;
    @Basic
    @Column(name = "pre_schd_total_rebate_int", nullable = true)
    private Integer preSchdTotalRebateInt;
    @Basic
    @Column(name = "post_schd_total_rebate_int", nullable = true)
    private Integer postSchdTotalRebateInt;
    @Basic
    @Column(name = "schd_total_rebate_int_adj", nullable = true)
    private Integer schdTotalRebateIntAdj;
    @Basic
    @Column(name = "pre_rebated_int", nullable = true)
    private Integer preRebatedInt;
    @Basic
    @Column(name = "post_rebated_int", nullable = true)
    private Integer postRebatedInt;
    @Basic
    @Column(name = "rebated_int_adj", nullable = true)
    private Integer rebatedIntAdj;
    @Basic
    @Column(name = "pre_schd_total_rebate_guar_fee", nullable = true)
    private Integer preSchdTotalRebateGuarFee;
    @Basic
    @Column(name = "post_schd_total_rebate_guar_fee", nullable = true)
    private Integer postSchdTotalRebateGuarFee;
    @Basic
    @Column(name = "schd_total_rebate_guar_fee_adj", nullable = true)
    private Integer schdTotalRebateGuarFeeAdj;
    @Basic
    @Column(name = "pre_rebated_guar_fee", nullable = true)
    private Integer preRebatedGuarFee;
    @Basic
    @Column(name = "post_rebated_guar_fee", nullable = true)
    private Integer postRebatedGuarFee;
    @Basic
    @Column(name = "rebated_guar_fee_adj", nullable = true)
    private Integer rebatedGuarFeeAdj;
    @Basic
    @Column(name = "pre_schd_total_rebate_pre_fee", nullable = true)
    private Integer preSchdTotalRebatePreFee;
    @Basic
    @Column(name = "post_schd_total_rebate_pre_fee", nullable = true)
    private Integer postSchdTotalRebatePreFee;
    @Basic
    @Column(name = "schd_total_rebate_pre_fee_adj", nullable = true)
    private Integer schdTotalRebatePreFeeAdj;
    @Basic
    @Column(name = "pre_rebated_pre_fee", nullable = true)
    private Integer preRebatedPreFee;
    @Basic
    @Column(name = "post_rebated_pre_fee", nullable = true)
    private Integer postRebatedPreFee;
    @Basic
    @Column(name = "rebated_pre_fee_adj", nullable = true)
    private Integer rebatedPreFeeAdj;
    @Basic
    @Column(name = "log_id", nullable = false, length = 36)
    private String logId;

}
