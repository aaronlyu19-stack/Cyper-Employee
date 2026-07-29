package cn.caijiajia.fundcore.bo.clearing.jointloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * 二清还款子分期快照表BO，数据库PO转BO
 *
 * @author huangshimin
 * @create 2025/5/20
 * @desc 二清还款快照表BO
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class SubRepayPlanSnapshotBo {

    private Long orderId;

    private String stageOrderNo;

    private String loanReceiptNo;

    private String stagePlanNo;

    private String fund;

    private String assetId;

    private Integer stageNo;

    private Integer totalStage;

    private String preRepayMode;

    private Date preAgreedRepayDate;

    private Integer preGraceDays;

    private Date preLatestRepayDate;

    private Byte preHbStatus;

    private Byte preFundStatus;

    private Date preHbRepaidTime;

    private Date preFundRepaidTime;

    private Boolean preAheadStatus;

    private Integer preFreePrincipal;

    private Integer preFreeInterest;

    private Integer preFreeCharge;

    private Integer preFreeFee;

    private Integer preFreeTotalAmount;

    private Integer preDuePrincipal;

    private Integer preDueInterest;

    private Integer preDueCharge;

    private Integer preDuePenalty;

    private Integer preDueBreachOverdue;

    private Integer preDueBreachEarlySettle;

    private Integer preDueFee;

    private Integer preDueReduAmount;

    private Integer preDueTotalAmount;

    private Integer preRepaidPrincipal;

    private Integer preRepaidInterest;

    private Integer preRepaidCharge;

    private Integer preRepaidPenalty;

    private Integer preRepaidBreachOverdue;

    private Integer preRepaidBreachEarlySettle;

    private Integer preRepaidFee;

    private Integer preRepaidTotalAmount;

    private Integer preUnpaidPrincipal;

    private Integer preUnpaidInterest;

    private Integer preUnpaidCharge;

    private Integer preUnpaidPenalty;

    private Integer preUnpaidBreachOverdue;

    private Integer preUnpaidBreachEarlySettle;

    private Integer preUnpaidFee;

    private Integer preUnpaidReduAmount;

    private Integer preUnpaidTotalAmount;

    private Integer preActualRepaidPrincipal;

    private Integer preActualRepaidInterest;

    private Integer preActualRepaidCharge;

    private Integer preActualRepaidPenalty;

    private Integer preActualRepaidBreachOverdue;

    private Integer preActualRepaidBreachEarlySettle;

    private Integer preActualRepaidFee;

    private Integer preActualRepaidTotalAmount;

    private String preLastPenaltyDate;

    private String preLastInterestDate;

    private String preLastActualRepaidDate;

    private String preReconState;

    private String preDueLabel;

    private String preActualLabel;

    private Date agreedRepayDate;

    private Integer graceDays;

    private Date latestRepayDate;

    private Byte hbStatus;

    private Byte fundStatus;

    private Date hbRepaidTime;

    private Date fundRepaidTime;

    private Boolean aheadStatus;

    private String repayMode;

    private Integer freePrincipal;

    private Integer freeInterest;

    private Integer freeCharge;

    private Integer freeFee;

    private Integer freeTotalAmount;

    private Integer duePrincipal;

    private Integer dueInterest;

    private Integer dueCharge;

    private Integer duePenalty;

    private Integer dueBreachOverdue;

    private Integer dueBreachEarlySettle;

    private Integer dueFee;

    private Integer dueReduAmount;

    private Integer dueTotalAmount;

    private Integer repaidPrincipal;

    private Integer repaidInterest;

    private Integer repaidCharge;

    private Integer repaidPenalty;

    private Integer repaidBreachOverdue;

    private Integer repaidBreachEarlySettle;

    private Integer repaidFee;

    private Integer repaidTotalAmount;

    private Integer unpaidPrincipal;

    private Integer unpaidInterest;

    private Integer unpaidCharge;

    private Integer unpaidPenalty;

    private Integer unpaidBreachOverdue;

    private Integer unpaidBreachEarlySettle;

    private Integer unpaidFee;

    private Integer unpaidReduAmount;

    private Integer unpaidTotalAmount;

    private Integer actualRepaidPrincipal;

    private Integer actualRepaidInterest;

    private Integer actualRepaidCharge;

    private Integer actualRepaidPenalty;

    private Integer actualRepaidBreachOverdue;

    private Integer actualRepaidBreachEarlySettle;

    private Integer actualRepaidFee;

    private Integer actualRepaidTotalAmount;

    private String lastPenaltyDate;

    private String lastInterestDate;

    private String lastActualRepaidDate;

    private String reconState;

    private String dueLabel;

    private String actualLabel;

    private Integer version;

    /**
     * 最后对账日期
     */
    private String lastReconDate;

    /**
     * 应结算日期
     */
    private String repaidDate;

    /**
     * 场景
     */
    private String scene;

    /**
     * 场景时间
     */
    private String sceneTime;

    private String rsv5;

    private Date createdAt;


    private Date updatedAt;


    private String extraComponent;
}
