package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
public class TermLogDO extends BaseDO {
    private String logUnionId;
    private String adjustId;
    private String uid;
    private String termId;
    private Integer termNo;
    private LoanEventEnum adjustType;
    private String billNo;
    private TermStatus preTermStatus;
    private TermStatus postTermStatus;
    private Indicator preTermOutAccount;
    private Indicator postTermOutAccount;
    private CompensateStatus preTermCompensatory;
    private CompensateStatus postTermCompensatory;
    private BuybackStatus preTermBuyback;
    private BuybackStatus postTermBuyback;
    private String repayScene;
    private LocalDate pmtDueDate;
    private LocalDate graceDate;
    private Integer overdueDays;
    private Indicator isExtend;
    private Integer postDueBal;
    private String payChannel;
    private String tagType;
    private LocalDateTime tagTime;
    private String tagContent;
    private String batchNo;
    private Integer preOrigSchdPrin;
    private Integer postOrigSchdPrin;
    private Integer preOrigSchdInt;
    private Integer postOrigSchdInt;
    private Integer preOrigSchdGuarFee;
    private Integer postOrigSchdGuarFee;
    private Integer preOrigSchdPen;
    private Integer postOrigSchdPen;
    private Integer preOrigSchdComp;
    private Integer postOrigSchdComp;
    private Integer preOrigSchdLateFee;
    private Integer postOrigSchdLateFee;
    private Integer preOrigSchdPreFee;
    private Integer postOrigSchdPreFee;
    private Integer prePaidPrin;
    private Integer postPaidPrin;
    private Integer prePaidInt;
    private Integer postPaidInt;
    private Integer prePaidPen;
    private Integer postPaidPen;
    private Integer prePaidComp;
    private Integer postPaidComp;
    private Integer prePaidLateFee;
    private Integer postPaidLateFee;
    private Integer prePaidGuarFee;
    private Integer postPaidGuaranteeFee;
    private Integer prePaidPreFee;
    private Integer postPaidPreFee;
    private Integer preSchdTotalPrin;
    private Integer postSchdTotalPrin;
    private Integer preSchdTotalInt;
    private Integer postSchdTotalInt;
    private Integer preSchdTotalGuarFee;
    private Integer postSchdTotalGuarFee;
    private Integer preSchdTotalPen;
    private Integer postSchdTotalPen;
    private Integer preSchdTotalComp;
    private Integer postSchdTotalComp;
    private Integer preSchdTotalLateFee;
    private Integer postSchdTotalLateFee;
    private Integer preSchdTotalPreFee;
    private Integer postSchdTotalPreFee;
    private Integer preUnpaidPrin;
    private Integer postUnpaidPrin;
    private Integer preUnpaidInt;
    private Integer postUnpaidInt;
    private Integer preUnpaidGuarFee;
    private Integer postUnpaidGuarFee;
    private Integer preUnpaidPen;
    private Integer postUnpaidPen;
    private Integer preUnpaidComp;
    private Integer postUnpaidComp;
    private Integer preUnpaidLateFee;
    private Integer postUnpaidLateFee;
    private Integer preUnpaidPreFee;
    private Integer postUnpaidPreFee;
    private Integer prePreFee;
    private Integer postPreFee;
    private Integer adjustCouponFeeReverse;
    private Integer adjustCouponWarrantyFeeReverse;
    private OverDueStage preOverdueStatus;
    private OverDueStage postOverdueStatus;
    private Integer termRepayAmt;
    private LocalDateTime transTime;
    private Integer origSchdPrinAdjust;
    private Integer origSchdIntAdjust;
    private Integer origSchdGuarFeeAdjust;
    private Integer origSchdPenAdjust;
    private Integer origSchdCompAdjust;
    private Integer origSchdLateFeeAdjust;
    private Integer origSchdPreFeeAdjust;
    private Integer schdTotalPrinAdjust;
    private Integer schdTotalIntAdjust;
    private Integer schdTotalGuarFeeAdjust;
    private Integer schdTotalPenAdjust;
    private Integer schdTotalCompAdjust;
    private Integer schdTotalLateFeeAdjust;
    private Integer schdTotalPreFeeAdjust;
    private Integer paidPrinAdjust;
    private Integer paidIntAdjust;
    private Integer paidGuarFeeAdjust;
    private Integer paidPenAdjust;
    private Integer paidCompAdjust;
    private Integer paidLateFeeAdjust;
    private Integer paidPreFeeAdjust;
    private Integer unpaidPrinAdjust;
    private Integer unpaidIntAdjust;
    private Integer unpaidGuarFeeAdjust;
    private Integer unpaidPenAdjust;
    private Integer unpaidCompAdjust;
    private Integer unpaidLateFeeAdjust;
    private Integer unpaidPreFeeAdjust;
    private Integer preCoupPrin;
    private Integer postCoupPrin;
    private Integer preCoupInt;
    private Integer postCoupInt;
    private Integer preCoupGuarFee;
    private Integer postCoupGuarFee;
    private Integer preCoupPen;
    private Integer postCoupPen;
    private Integer preCoupComp;
    private Integer postCoupComp;
    private Integer preCoupLateFee;
    private Integer postCoupLateFee;
    private Integer preCoupPreFee;
    private Integer postCoupPreFee;
    private Integer preAcctingInt;
    private Integer postAcctingInt;
    private Integer coupPrinAdjust;
    private Integer coupIntAdjust;
    private Integer coupGuarFeeAdjust;
    private Integer coupPenAdjust;
    private Integer coupCompAdjust;
    private Integer coupLateFeeAdjust;
    private Integer coupPreFeeAdjust;
    private Integer preAdjPrin;
    private Integer postAdjPrin;
    private Integer adjPrinAdjust;
    private Integer preAdjInt;
    private Integer postAdjInt;
    private Integer adjIntAdjust;
    private Integer preAdjGuarFee;
    private Integer postAdjGuarFee;
    private Integer adjGuarFeeAdjust;
    private Integer preAdjPen;
    private Integer postAdjPen;
    private Integer adjPenAdjust;
    private Integer preAdjComp;
    private Integer postAdjComp;
    private Integer adjCompAdjust;
    private Integer preAdjLateFee;
    private Integer postAdjLateFee;
    private Integer adjLateFeeAdjust;
    private Integer preAdjPreFee;
    private Integer postAdjPreFee;
    private Integer adjPreFeeAdjust;
    private Integer preRefundPrin;
    private Integer postRefundPrin;
    private Integer refundPrinAdjust;
    private Integer preRefundInt;
    private Integer postRefundInt;
    private Integer refundIntAdjust;
    private Integer preRefundGuarFee;
    private Integer postRefundGuarFee;
    private Integer refundGuarFeeAdjust;
    private Integer preRefundPen;
    private Integer postRefundPen;
    private Integer refundPenAdjust;
    private Integer preRefundComp;
    private Integer postRefundComp;
    private Integer refundCompAdjust;
    private Integer preRefundLateFee;
    private Integer postRefundLateFee;
    private Integer refundLateFeeAdjust;
    private Integer preRefundPreFee;
    private Integer postRefundPreFee;
    private Integer refundPreFeeAdjust;
    private Integer preRefundDepBal;
    private Integer postRefundDepBal;
    private Integer refundDepBalAdjust;
    private Integer preSchdTotalRebateAmt;
    private Integer postSchdTotalRebateAmt;
    private Integer schdTotalRebateAmtAdj;
    private Integer preRebatedAmt;
    private Integer postRebatedAmt;
    private Integer rebatedAmtAdj;
    private Integer preSchdTotalRebatePrin;
    private Integer postSchdTotalRebatePrin;
    private Integer schdTotalRebatePrinAdj;
    private Integer preRebatedPrin;
    private Integer postRebatedPrin;
    private Integer rebatedPrinAdj;
    private Integer preSchdTotalRebateInt;
    private Integer postSchdTotalRebateInt;
    private Integer schdTotalRebateIntAdj;
    private Integer preRebatedInt;
    private Integer postRebatedInt;
    private Integer rebatedIntAdj;
    private Integer preSchdTotalRebateGuarFee;
    private Integer postSchdTotalRebateGuarFee;
    private Integer schdTotalRebateGuarFeeAdj;
    private Integer preRebatedGuarFee;
    private Integer postRebatedGuarFee;
    private Integer rebatedGuarFeeAdj;
    private Integer preSchdTotalRebatePreFee;
    private Integer postSchdTotalRebatePreFee;
    private Integer schdTotalRebatePreFeeAdj;
    private Integer preRebatedPreFee;
    private Integer postRebatedPreFee;
    private Integer rebatedPreFeeAdj;
    private String logId;
    /**
     * 版本号
     */
    private Integer bizVersion;
    /**
     * 结清类型
     */
    private PaidOutType paidOutType;
    /**
     * 应还总金额（前）
     */
    private Integer preSchdTotalAmt;
    /**
     * 应还总金额（后）
     */
    private Integer postSchdTotalAmt;
    /**
     * 应还总金额调整
     */
    private Integer schdTotalAmtAdjust;
    /**
     * 还款值（前）
     */
    private Integer prePaidAmt;
    /**
     * 还款值（后）
     */
    private Integer postPaidAmt;
    /**
     * 还款值调整
     */
    private Integer paidAmtAdjust;
    /**
     * 未还金额（前）
     */
    private Integer preUnpaidAmt;
    /**
     * 未还金额（后）
     */
    private Integer postUnpaidAmt;
    /**
     * 未还金额调整
     */
    private Integer unpaidAmtAdjust;

    /**
     * 归属主体前值
     */
    private String preOwnedOrg;

    /**
     * 归属主体后值
     */
    private String postOwnedOrg;

}
