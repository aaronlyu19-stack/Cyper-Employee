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
import java.util.Date;

/**
 * 子分期变更日志
 *
 * @author zfl
 * @date 2025/5/13 10:30
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_sub_term_log")
public class ClsSubTermLogEntity extends BaseEntity {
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
    private Integer termNo;

    @Basic
    @Column(name = "adjust_type", nullable = false, length = 24)
    private String adjustType;

    @Basic
    @Column(name = "sub_bill_no", nullable = false, length = 45)
    private String subBillNo;

    @Basic
    @Column(name = "pre_term_status", length = 1)
    private String preTermStatus;

    @Basic
    @Column(name = "post_term_status", nullable = false, length = 1)
    private String postTermStatus;

    @Basic
    @Column(name = "pre_term_out_account", length = 1)
    private String preTermOutAccount;

    @Basic
    @Column(name = "post_term_out_account", length = 1)
    private String postTermOutAccount;

    @Basic
    @Column(name = "pre_term_compensatory", length = 1)
    private String preTermCompensatory;

    @Basic
    @Column(name = "post_term_compensatory", length = 1)
    private String postTermCompensatory;

    @Basic
    @Column(name = "repay_scene", length = 45)
    private String repayScene;

    @Basic
    @Column(name = "pmt_due_date")
    private Date pmtDueDate;

    @Basic
    @Column(name = "grace_date")
    private Date graceDate;

    @Basic
    @Column(name = "pay_channel", length = 64)
    private String payChannel;

    @Basic
    @Column(name = "pre_orig_schd_prin")
    private Integer preOrigSchdPrin;

    @Basic
    @Column(name = "post_orig_schd_prin")
    private Integer postOrigSchdPrin;

    @Basic
    @Column(name = "orig_schd_prin_adjust")
    private Integer origSchdPrinAdjust;

    @Basic
    @Column(name = "pre_orig_schd_int")
    private Integer preOrigSchdInt;

    @Basic
    @Column(name = "post_orig_schd_int")
    private Integer postOrigSchdInt;

    @Basic
    @Column(name = "orig_schd_int_adjust")
    private Integer origSchdIntAdjust;

    @Basic
    @Column(name = "pre_orig_schd_guar_fee")
    private Integer preOrigSchdGuarFee;

    @Basic
    @Column(name = "post_orig_schd_guar_fee")
    private Integer postOrigSchdGuarFee;

    @Basic
    @Column(name = "orig_schd_guar_fee_adjust")
    private Integer origSchdGuarFeeAdjust;

    @Basic
    @Column(name = "pre_orig_schd_pen")
    private Integer preOrigSchdPen;

    @Basic
    @Column(name = "post_orig_schd_pen")
    private Integer postOrigSchdPen;

    @Basic
    @Column(name = "orig_schd_pen_adjust")
    private Integer origSchdPenAdjust;

    @Basic
    @Column(name = "pre_orig_schd_pre_fee")
    private Integer preOrigSchdPreFee;

    @Basic
    @Column(name = "post_orig_schd_pre_fee")
    private Integer postOrigSchdPreFee;

    @Basic
    @Column(name = "orig_schd_pre_fee_adjust")
    private Integer origSchdPreFeeAdjust;

    @Basic
    @Column(name = "pre_paid_prin")
    private Integer prePaidPrin;

    @Basic
    @Column(name = "post_paid_prin")
    private Integer postPaidPrin;

    @Basic
    @Column(name = "paid_prin_adjust")
    private Integer paidPrinAdjust;

    @Basic
    @Column(name = "pre_paid_int")
    private Integer prePaidInt;

    @Basic
    @Column(name = "post_paid_int")
    private Integer postPaidInt;

    @Basic
    @Column(name = "paid_int_adjust")
    private Integer paidIntAdjust;

    @Basic
    @Column(name = "pre_paid_pen")
    private Integer prePaidPen;

    @Basic
    @Column(name = "post_paid_pen")
    private Integer postPaidPen;

    @Basic
    @Column(name = "paid_pen_adjust")
    private Integer paidPenAdjust;

    @Basic
    @Column(name = "pre_paid_guar_fee")
    private Integer prePaidGuarFee;

    @Basic
    @Column(name = "post_paid_guarantee_fee")
    private Integer postPaidGuaranteeFee;

    @Basic
    @Column(name = "paid_guar_fee_adjust")
    private Integer paidGuarFeeAdjust;

    @Basic
    @Column(name = "pre_paid_pre_fee")
    private Integer prePaidPreFee;

    @Basic
    @Column(name = "post_paid_pre_fee")
    private Integer postPaidPreFee;

    @Basic
    @Column(name = "paid_pre_fee_adjust")
    private Integer paidPreFeeAdjust;

    @Basic
    @Column(name = "pre_schd_total_prin")
    private Integer preSchdTotalPrin;

    @Basic
    @Column(name = "post_schd_total_prin")
    private Integer postSchdTotalPrin;

    @Basic
    @Column(name = "schd_total_prin_adjust")
    private Integer schdTotalPrinAdjust;

    @Basic
    @Column(name = "pre_schd_total_int")
    private Integer preSchdTotalInt;

    @Basic
    @Column(name = "post_schd_total_int")
    private Integer postSchdTotalInt;

    @Basic
    @Column(name = "schd_total_int_adjust")
    private Integer schdTotalIntAdjust;

    @Basic
    @Column(name = "pre_schd_total_guar_fee")
    private Integer preSchdTotalGuarFee;

    @Basic
    @Column(name = "post_schd_total_guar_fee")
    private Integer postSchdTotalGuarFee;

    @Basic
    @Column(name = "schd_total_guar_fee_adjust")
    private Integer schdTotalGuarFeeAdjust;

    @Basic
    @Column(name = "pre_schd_total_pen")
    private Integer preSchdTotalPen;

    @Basic
    @Column(name = "post_schd_total_pen")
    private Integer postSchdTotalPen;

    @Basic
    @Column(name = "schd_total_pen_adjust")
    private Integer schdTotalPenAdjust;

    @Basic
    @Column(name = "pre_schd_total_pre_fee")
    private Integer preSchdTotalPreFee;

    @Basic
    @Column(name = "post_schd_total_pre_fee")
    private Integer postSchdTotalPreFee;

    @Basic
    @Column(name = "schd_total_pre_fee_adjust")
    private Integer schdTotalPreFeeAdjust;

    @Basic
    @Column(name = "pre_unpaid_prin")
    private Integer preUnpaidPrin;

    @Basic
    @Column(name = "post_unpaid_prin")
    private Integer postUnpaidPrin;

    @Basic
    @Column(name = "unpaid_prin_adjust")
    private Integer unpaidPrinAdjust;

    @Basic
    @Column(name = "pre_unpaid_int")
    private Integer preUnpaidInt;

    @Basic
    @Column(name = "post_unpaid_int")
    private Integer postUnpaidInt;

    @Basic
    @Column(name = "unpaid_int_adjust")
    private Integer unpaidIntAdjust;

    @Basic
    @Column(name = "pre_unpaid_guar_fee")
    private Integer preUnpaidGuarFee;

    @Basic
    @Column(name = "post_unpaid_guar_fee")
    private Integer postUnpaidGuarFee;

    @Basic
    @Column(name = "unpaid_guar_fee_adjust")
    private Integer unpaidGuarFeeAdjust;

    @Basic
    @Column(name = "pre_unpaid_pen")
    private Integer preUnpaidPen;

    @Basic
    @Column(name = "post_unpaid_pen")
    private Integer postUnpaidPen;

    @Basic
    @Column(name = "unpaid_pen_adjust")
    private Integer unpaidPenAdjust;

    @Basic
    @Column(name = "pre_unpaid_pre_fee")
    private Integer preUnpaidPreFee;

    @Basic
    @Column(name = "post_unpaid_pre_fee")
    private Integer postUnpaidPreFee;

    @Basic
    @Column(name = "unpaid_pre_fee_adjust")
    private Integer unpaidPreFeeAdjust;

    @Basic
    @Column(name = "adjust_coupon_fee_reverse")
    private Integer adjustCouponFeeReverse;

    @Basic
    @Column(name = "adjust_coupon_warranty_fee_reverse")
    private Integer adjustCouponWarrantyFeeReverse;

    @Basic
    @Column(name = "term_repay_amt")
    private Integer termRepayAmt;

    @Basic
    @Column(name = "trans_time")
    private Date transTime;

    @Basic
    @Column(name = "pre_coup_prin")
    private Integer preCoupPrin;

    @Basic
    @Column(name = "post_coup_prin")
    private Integer postCoupPrin;

    @Basic
    @Column(name = "pre_coup_int")
    private Integer preCoupInt;

    @Basic
    @Column(name = "post_coup_int")
    private Integer postCoupInt;

    @Basic
    @Column(name = "pre_coup_guar_fee")
    private Integer preCoupGuarFee;

    @Basic
    @Column(name = "post_coup_guar_fee")
    private Integer postCoupGuarFee;

    @Basic
    @Column(name = "pre_coup_pen")
    private Integer preCoupPen;

    @Basic
    @Column(name = "post_coup_pen")
    private Integer postCoupPen;

    @Basic
    @Column(name = "pre_coup_pre_fee")
    private Integer preCoupPreFee;

    @Basic
    @Column(name = "post_coup_pre_fee")
    private Integer postCoupPreFee;

    @Basic
    @Column(name = "pre_accting_int")
    private Integer preAcctingInt;

    @Basic
    @Column(name = "post_accting_int")
    private Integer postAcctingInt;

    @Basic
    @Column(name = "coup_prin_adjust")
    private Integer coupPrinAdjust;

    @Basic
    @Column(name = "coup_int_adjust")
    private Integer coupIntAdjust;

    @Basic
    @Column(name = "coup_guar_fee_adjust")
    private Integer coupGuarFeeAdjust;

    @Basic
    @Column(name = "coup_pen_adjust")
    private Integer coupPenAdjust;

    @Basic
    @Column(name = "coup_pre_fee_adjust")
    private Integer coupPreFeeAdjust;

    @Basic
    @Column(name = "pre_adj_prin")
    private Integer preAdjPrin;

    @Basic
    @Column(name = "post_adj_prin")
    private Integer postAdjPrin;

    @Basic
    @Column(name = "adj_prin_adjust")
    private Integer adjPrinAdjust;

    @Basic
    @Column(name = "pre_adj_int")
    private Integer preAdjInt;

    @Basic
    @Column(name = "post_adj_int")
    private Integer postAdjInt;

    @Basic
    @Column(name = "adj_int_adjust")
    private Integer adjIntAdjust;

    @Basic
    @Column(name = "pre_adj_guar_fee")
    private Integer preAdjGuarFee;

    @Basic
    @Column(name = "post_adj_guar_fee")
    private Integer postAdjGuarFee;

    @Basic
    @Column(name = "adj_guar_fee_adjust")
    private Integer adjGuarFeeAdjust;

    @Basic
    @Column(name = "pre_adj_pen")
    private Integer preAdjPen;

    @Basic
    @Column(name = "post_adj_pen")
    private Integer postAdjPen;

    @Basic
    @Column(name = "adj_pen_adjust")
    private Integer adjPenAdjust;

    @Basic
    @Column(name = "pre_adj_pre_fee")
    private Integer preAdjPreFee;

    @Basic
    @Column(name = "post_adj_pre_fee")
    private Integer postAdjPreFee;

    @Basic
    @Column(name = "adj_pre_fee_adjust")
    private Integer adjPreFeeAdjust;

    @Basic
    @Column(name = "pre_refund_prin")
    private Integer preRefundPrin;

    @Basic
    @Column(name = "post_refund_prin")
    private Integer postRefundPrin;

    @Basic
    @Column(name = "refund_prin_adjust")
    private Integer refundPrinAdjust;

    @Basic
    @Column(name = "pre_refund_int")
    private Integer preRefundInt;

    @Basic
    @Column(name = "post_refund_int")
    private Integer postRefundInt;

    @Basic
    @Column(name = "refund_int_adjust")
    private Integer refundIntAdjust;

    @Basic
    @Column(name = "pre_refund_guar_fee")
    private Integer preRefundGuarFee;

    @Basic
    @Column(name = "post_refund_guar_fee")
    private Integer postRefundGuarFee;

    @Basic
    @Column(name = "refund_guar_fee_adjust")
    private Integer refundGuarFeeAdjust;

    @Basic
    @Column(name = "pre_refund_dep_bal")
    private Integer preRefundDepBal;

    @Basic
    @Column(name = "post_refund_dep_bal")
    private Integer postRefundDepBal;

    @Basic
    @Column(name = "refund_dep_bal_adjust")
    private Integer refundDepBalAdjust;

    @Basic
    @Column(name = "biz_version")
    private Integer bizVersion;

    @Basic
    @Column(name = "log_id", length = 36)
    private String logId;
}
