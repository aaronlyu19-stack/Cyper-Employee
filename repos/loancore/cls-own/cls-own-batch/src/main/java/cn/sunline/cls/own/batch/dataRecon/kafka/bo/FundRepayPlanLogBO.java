
package cn.sunline.cls.own.batch.dataRecon.kafka.bo;

import cn.caijiajia.accountbalance.common.constant.OrderStatusEnum;
import cn.caijiajia.standingbook.common.constants.FundExecuteStatusEnum;
import cn.caijiajia.standingbook.common.constants.TCStatusEnum;
import cn.caijiajia.standingbook.common.constants.fundwall.FundWallEventEnum;
import cn.caijiajia.standingbook.common.utils.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@Data
@Setter
@Getter
public class FundRepayPlanLogBO {

    private Long id;

    private Long orderId;

    private Long bizSerialId;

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

    private Integer preHbStatus;

    private Integer preFundStatus;

    private Date preHbRepaidTime;

    private Date preFundRepaidTime;

    private Integer preAheadStatus;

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

    private Integer hbStatus;

    private Integer fundStatus;

    private Date hbRepaidTime;

    private Date fundRepaidTime;

    private Integer aheadStatus;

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

    private String rsv1;

    // 应结日期
    private String rsv2;

    private String rsv3;

    private String rsv4;

    private String rsv5;

    private String extraContent; // 基本废弃，用下面的extraComponent
    private String extraComponent;

    private String status;

    private String tcStatus;

    private Integer stdVersion;

    private Integer shardNum;

    private FundWallEventEnum fundWallEventEnum; // 新增业务类型，来自rsv3

    private Date eventTime; // 新增扩展字段，来自rsv4
    private String eventType; // 新增扩展字段，来自rsv3

    private Date occurTime; // 用于存储上游创建时间


    public static Map<String, String> KEY_MAPPING = new HashMap<>(256);

    public static FundRepayPlanLogBO parseFromJsonObject(JSONObject jsonObject) {
        KEY_MAPPING.entrySet().stream()
                .filter(kv -> jsonObject.containsKey(kv.getKey()))
                .forEach(kv -> {
                    jsonObject.put(kv.getValue(), jsonObject.getString(kv.getKey()));
                    jsonObject.remove(kv.getKey());
                });

        // 上游创建时间
        FundRepayPlanLogBO fundRepayPlanLogBO = jsonObject.toJavaObject(FundRepayPlanLogBO.class);
        fundRepayPlanLogBO.setFundWallEventEnum(FundWallEventEnum.parseFromString(fundRepayPlanLogBO.getRsv3()));
        if (null != fundRepayPlanLogBO.getFundWallEventEnum()) {
            fundRepayPlanLogBO.setEventType(fundRepayPlanLogBO.getRsv3());
        }
        if (null != fundRepayPlanLogBO.getRsv4()) {
            fundRepayPlanLogBO.setEventTime(DateUtils.toDatTime(fundRepayPlanLogBO.getRsv4()));
        }
        fundRepayPlanLogBO.setStdVersion(1);
        fundRepayPlanLogBO.setStatus(FundExecuteStatusEnum.NOT_EXECUTE.name());
        fundRepayPlanLogBO.setTcStatus(TCStatusEnum.INIT.name());
        fundRepayPlanLogBO.setExtraContent("{}");
        return fundRepayPlanLogBO;
    }

    public OrderStatusEnum getFundStatusName() {
        switch(fundStatus) {
            case 1:
            case 2:
                return OrderStatusEnum.LENDING;
            case 3:
                return OrderStatusEnum.PAY_OFF;
            default:
                break;
        }
        return null;
    }
    static {
        Stream.of(
                "new_order_id",
                "new_stage_order_no",
                "new_stage_plan_no",
                "new_stage_no",
                "new_total_stage",
                "new_repay_date",
                "new_principal",
                "new_interest",
                "new_total_amount",
                "new_fund",
                "new_hb_status",
                "new_hb_repaid_time",
                "new_fund_status",
                "new_fund_repaid_time",
                "new_actual_amount",
                "new_fund_repay_request_id",
                "new_updated_at",
                "new_biz_serial",
                "new_trans_serial",
                "new_recon_state",
                "new_fee",
                "new_hb_pre_status",
                "new_fund_pre_status",
                "new_loan_receipt_no",
                "new_extra_param",
                "new_is_settle_up_start",
                "new_is_margin",
                "new_over_fee",
                "new_damage_fee",
                "new_asset_id",
                "new_pre_repay_mode",
                "new_pre_agreed_repay_date",
                "new_pre_grace_days",
                "new_pre_latest_repay_date",
                "new_pre_hb_status",
                "new_pre_fund_status",
                "new_pre_hb_repaid_time",
                "new_pre_fund_repaid_time",
                "new_pre_ahead_status",
                "new_pre_free_principal",
                "new_pre_free_interest",
                "new_pre_free_charge",
                "new_pre_free_fee",
                "new_pre_free_total_amount",
                "new_pre_due_principal",
                "new_pre_due_interest",
                "new_pre_due_charge",
                "new_pre_due_penalty",
                "new_pre_due_breach_overdue",
                "new_pre_due_breach_early_settle",
                "new_pre_due_fee",
                "new_pre_due_redu_amount",
                "new_pre_due_total_amount",
                "new_pre_repaid_principal",
                "new_pre_repaid_interest",
                "new_pre_repaid_charge",
                "new_pre_repaid_penalty",
                "new_pre_repaid_breach_overdue",
                "new_pre_repaid_breach_early_settle",
                "new_pre_repaid_fee",
                "new_pre_repaid_total_amount",
                "new_pre_unpaid_principal",
                "new_pre_unpaid_interest",
                "new_pre_unpaid_charge",
                "new_pre_unpaid_penalty",
                "new_pre_unpaid_breach_overdue",
                "new_pre_unpaid_breach_early_settle",
                "new_pre_unpaid_fee",
                "new_pre_unpaid_redu_amount",
                "new_pre_unpaid_total_amount",
                "new_pre_actual_repaid_principal",
                "new_pre_actual_repaid_interest",
                "new_pre_actual_repaid_charge",
                "new_pre_actual_repaid_penalty",
                "new_pre_actual_repaid_breach_overdue",
                "new_pre_actual_repaid_breach_early_settle",
                "new_pre_actual_repaid_fee",
                "new_pre_actual_repaid_total_amount",
                "new_pre_last_penalty_date",
                "new_pre_last_interest_date",
                "new_pre_last_actual_repaid_date",
                "new_pre_recon_state",
                "new_pre_due_label",
                "new_pre_actual_label",
                "new_agreed_repay_date",
                "new_grace_days",
                "new_latest_repay_date",
                "new_hb_status",
                "new_fund_status",
                "new_hb_repaid_time",
                "new_fund_repaid_time",
                "new_ahead_status",
                "new_repay_mode",
                "new_free_principal",
                "new_free_interest",
                "new_free_charge",
                "new_free_fee",
                "new_free_total_amount",
                "new_due_principal",
                "new_due_interest",
                "new_due_charge",
                "new_due_penalty",
                "new_due_breach_overdue",
                "new_due_breach_early_settle",
                "new_due_fee",
                "new_due_redu_amount",
                "new_due_total_amount",
                "new_repaid_principal",
                "new_repaid_interest",
                "new_repaid_charge",
                "new_repaid_penalty",
                "new_repaid_breach_overdue",
                "new_repaid_breach_early_settle",
                "new_repaid_fee",
                "new_repaid_total_amount",
                "new_unpaid_principal",
                "new_unpaid_interest",
                "new_unpaid_charge",
                "new_unpaid_penalty",
                "new_unpaid_breach_overdue",
                "new_unpaid_breach_early_settle",
                "new_unpaid_fee",
                "new_unpaid_redu_amount",
                "new_unpaid_total_amount",
                "new_actual_repaid_principal",
                "new_actual_repaid_interest",
                "new_actual_repaid_charge",
                "new_actual_repaid_penalty",
                "new_actual_repaid_breach_overdue",
                "new_actual_repaid_breach_early_settle",
                "new_actual_repaid_fee",
                "new_actual_repaid_total_amount",
                "new_last_penalty_date",
                "new_last_interest_date",
                "new_last_actual_repaid_date",
                "new_recon_state",
                "new_due_label",
                "new_actual_label",
                "new_version",
                "new_rsv1",
                "new_rsv2",
                "new_rsv3",
                "new_rsv4",
                "new_rsv5",
                "new_extra_component"
        ).forEach(e -> KEY_MAPPING.put(e, e.replace("new_", "")));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getBizSerialId() {
        return bizSerialId;
    }

    public void setBizSerialId(Long bizSerialId) {
        this.bizSerialId = bizSerialId;
    }

    public String getStageOrderNo() {
        return stageOrderNo;
    }

    public void setStageOrderNo(String stageOrderNo) {
        this.stageOrderNo = stageOrderNo;
    }

    public String getLoanReceiptNo() {
        return loanReceiptNo;
    }

    public void setLoanReceiptNo(String loanReceiptNo) {
        this.loanReceiptNo = loanReceiptNo;
    }

    public String getStagePlanNo() {
        return stagePlanNo;
    }

    public void setStagePlanNo(String stagePlanNo) {
        this.stagePlanNo = stagePlanNo;
    }

    public String getFund() {
        return fund;
    }

    public void setFund(String fund) {
        this.fund = fund;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public Integer getStageNo() {
        return stageNo;
    }

    public void setStageNo(Integer stageNo) {
        this.stageNo = stageNo;
    }

    public Integer getTotalStage() {
        return totalStage;
    }

    public void setTotalStage(Integer totalStage) {
        this.totalStage = totalStage;
    }

    public String getPreRepayMode() {
        return preRepayMode;
    }

    public void setPreRepayMode(String preRepayMode) {
        this.preRepayMode = preRepayMode;
    }

    public Date getPreAgreedRepayDate() {
        return preAgreedRepayDate;
    }

    public void setPreAgreedRepayDate(Date preAgreedRepayDate) {
        this.preAgreedRepayDate = preAgreedRepayDate;
    }

    public Integer getPreGraceDays() {
        return preGraceDays;
    }

    public void setPreGraceDays(Integer preGraceDays) {
        this.preGraceDays = preGraceDays;
    }

    public Date getPreLatestRepayDate() {
        return preLatestRepayDate;
    }

    public void setPreLatestRepayDate(Date preLatestRepayDate) {
        this.preLatestRepayDate = preLatestRepayDate;
    }

    public Integer getPreHbStatus() {
        return preHbStatus;
    }

    public void setPreHbStatus(Integer preHbStatus) {
        this.preHbStatus = preHbStatus;
    }

    public Integer getPreFundStatus() {
        return preFundStatus;
    }

    public void setPreFundStatus(Integer preFundStatus) {
        this.preFundStatus = preFundStatus;
    }

    public Date getPreHbRepaidTime() {
        return preHbRepaidTime;
    }

    public void setPreHbRepaidTime(Date preHbRepaidTime) {
        this.preHbRepaidTime = preHbRepaidTime;
    }

    public Date getPreFundRepaidTime() {
        return preFundRepaidTime;
    }

    public void setPreFundRepaidTime(Date preFundRepaidTime) {
        this.preFundRepaidTime = preFundRepaidTime;
    }

    public Integer getPreAheadStatus() {
        return preAheadStatus;
    }

    public void setPreAheadStatus(Integer preAheadStatus) {
        this.preAheadStatus = preAheadStatus;
    }

    public Integer getPreFreePrincipal() {
        return preFreePrincipal;
    }

    public void setPreFreePrincipal(Integer preFreePrincipal) {
        this.preFreePrincipal = preFreePrincipal;
    }

    public Integer getPreFreeInterest() {
        return preFreeInterest;
    }

    public void setPreFreeInterest(Integer preFreeInterest) {
        this.preFreeInterest = preFreeInterest;
    }

    public Integer getPreFreeCharge() {
        return preFreeCharge;
    }

    public void setPreFreeCharge(Integer preFreeCharge) {
        this.preFreeCharge = preFreeCharge;
    }

    public Integer getPreFreeFee() {
        return preFreeFee;
    }

    public void setPreFreeFee(Integer preFreeFee) {
        this.preFreeFee = preFreeFee;
    }

    public Integer getPreFreeTotalAmount() {
        return preFreeTotalAmount;
    }

    public void setPreFreeTotalAmount(Integer preFreeTotalAmount) {
        this.preFreeTotalAmount = preFreeTotalAmount;
    }

    public Integer getPreDuePrincipal() {
        return preDuePrincipal;
    }

    public void setPreDuePrincipal(Integer preDuePrincipal) {
        this.preDuePrincipal = preDuePrincipal;
    }

    public Integer getPreDueInterest() {
        return preDueInterest;
    }

    public void setPreDueInterest(Integer preDueInterest) {
        this.preDueInterest = preDueInterest;
    }

    public Integer getPreDueCharge() {
        return preDueCharge;
    }

    public void setPreDueCharge(Integer preDueCharge) {
        this.preDueCharge = preDueCharge;
    }

    public Integer getPreDuePenalty() {
        return preDuePenalty;
    }

    public void setPreDuePenalty(Integer preDuePenalty) {
        this.preDuePenalty = preDuePenalty;
    }

    public Integer getPreDueBreachOverdue() {
        return preDueBreachOverdue;
    }

    public void setPreDueBreachOverdue(Integer preDueBreachOverdue) {
        this.preDueBreachOverdue = preDueBreachOverdue;
    }

    public Integer getPreDueBreachEarlySettle() {
        return preDueBreachEarlySettle;
    }

    public void setPreDueBreachEarlySettle(Integer preDueBreachEarlySettle) {
        this.preDueBreachEarlySettle = preDueBreachEarlySettle;
    }

    public Integer getPreDueFee() {
        return preDueFee;
    }

    public void setPreDueFee(Integer preDueFee) {
        this.preDueFee = preDueFee;
    }

    public Integer getPreDueReduAmount() {
        return preDueReduAmount;
    }

    public void setPreDueReduAmount(Integer preDueReduAmount) {
        this.preDueReduAmount = preDueReduAmount;
    }

    public Integer getPreDueTotalAmount() {
        return preDueTotalAmount;
    }

    public void setPreDueTotalAmount(Integer preDueTotalAmount) {
        this.preDueTotalAmount = preDueTotalAmount;
    }

    public Integer getPreRepaidPrincipal() {
        return preRepaidPrincipal;
    }

    public void setPreRepaidPrincipal(Integer preRepaidPrincipal) {
        this.preRepaidPrincipal = preRepaidPrincipal;
    }

    public Integer getPreRepaidInterest() {
        return preRepaidInterest;
    }

    public void setPreRepaidInterest(Integer preRepaidInterest) {
        this.preRepaidInterest = preRepaidInterest;
    }

    public Integer getPreRepaidCharge() {
        return preRepaidCharge;
    }

    public void setPreRepaidCharge(Integer preRepaidCharge) {
        this.preRepaidCharge = preRepaidCharge;
    }

    public Integer getPreRepaidPenalty() {
        return preRepaidPenalty;
    }

    public void setPreRepaidPenalty(Integer preRepaidPenalty) {
        this.preRepaidPenalty = preRepaidPenalty;
    }

    public Integer getPreRepaidBreachOverdue() {
        return preRepaidBreachOverdue;
    }

    public void setPreRepaidBreachOverdue(Integer preRepaidBreachOverdue) {
        this.preRepaidBreachOverdue = preRepaidBreachOverdue;
    }

    public Integer getPreRepaidBreachEarlySettle() {
        return preRepaidBreachEarlySettle;
    }

    public void setPreRepaidBreachEarlySettle(Integer preRepaidBreachEarlySettle) {
        this.preRepaidBreachEarlySettle = preRepaidBreachEarlySettle;
    }

    public Integer getPreRepaidFee() {
        return preRepaidFee;
    }

    public void setPreRepaidFee(Integer preRepaidFee) {
        this.preRepaidFee = preRepaidFee;
    }

    public Integer getPreRepaidTotalAmount() {
        return preRepaidTotalAmount;
    }

    public void setPreRepaidTotalAmount(Integer preRepaidTotalAmount) {
        this.preRepaidTotalAmount = preRepaidTotalAmount;
    }

    public Integer getPreUnpaidPrincipal() {
        return preUnpaidPrincipal;
    }

    public void setPreUnpaidPrincipal(Integer preUnpaidPrincipal) {
        this.preUnpaidPrincipal = preUnpaidPrincipal;
    }

    public Integer getPreUnpaidInterest() {
        return preUnpaidInterest;
    }

    public void setPreUnpaidInterest(Integer preUnpaidInterest) {
        this.preUnpaidInterest = preUnpaidInterest;
    }

    public Integer getPreUnpaidCharge() {
        return preUnpaidCharge;
    }

    public void setPreUnpaidCharge(Integer preUnpaidCharge) {
        this.preUnpaidCharge = preUnpaidCharge;
    }

    public Integer getPreUnpaidPenalty() {
        return preUnpaidPenalty;
    }

    public void setPreUnpaidPenalty(Integer preUnpaidPenalty) {
        this.preUnpaidPenalty = preUnpaidPenalty;
    }

    public Integer getPreUnpaidBreachOverdue() {
        return preUnpaidBreachOverdue;
    }

    public void setPreUnpaidBreachOverdue(Integer preUnpaidBreachOverdue) {
        this.preUnpaidBreachOverdue = preUnpaidBreachOverdue;
    }

    public Integer getPreUnpaidBreachEarlySettle() {
        return preUnpaidBreachEarlySettle;
    }

    public void setPreUnpaidBreachEarlySettle(Integer preUnpaidBreachEarlySettle) {
        this.preUnpaidBreachEarlySettle = preUnpaidBreachEarlySettle;
    }

    public Integer getPreUnpaidFee() {
        return preUnpaidFee;
    }

    public void setPreUnpaidFee(Integer preUnpaidFee) {
        this.preUnpaidFee = preUnpaidFee;
    }

    public Integer getPreUnpaidReduAmount() {
        return preUnpaidReduAmount;
    }

    public void setPreUnpaidReduAmount(Integer preUnpaidReduAmount) {
        this.preUnpaidReduAmount = preUnpaidReduAmount;
    }

    public Integer getPreUnpaidTotalAmount() {
        return preUnpaidTotalAmount;
    }

    public void setPreUnpaidTotalAmount(Integer preUnpaidTotalAmount) {
        this.preUnpaidTotalAmount = preUnpaidTotalAmount;
    }

    public Integer getPreActualRepaidPrincipal() {
        return preActualRepaidPrincipal;
    }

    public void setPreActualRepaidPrincipal(Integer preActualRepaidPrincipal) {
        this.preActualRepaidPrincipal = preActualRepaidPrincipal;
    }

    public Integer getPreActualRepaidInterest() {
        return preActualRepaidInterest;
    }

    public void setPreActualRepaidInterest(Integer preActualRepaidInterest) {
        this.preActualRepaidInterest = preActualRepaidInterest;
    }

    public Integer getPreActualRepaidCharge() {
        return preActualRepaidCharge;
    }

    public void setPreActualRepaidCharge(Integer preActualRepaidCharge) {
        this.preActualRepaidCharge = preActualRepaidCharge;
    }

    public Integer getPreActualRepaidPenalty() {
        return preActualRepaidPenalty;
    }

    public void setPreActualRepaidPenalty(Integer preActualRepaidPenalty) {
        this.preActualRepaidPenalty = preActualRepaidPenalty;
    }

    public Integer getPreActualRepaidBreachOverdue() {
        return preActualRepaidBreachOverdue;
    }

    public void setPreActualRepaidBreachOverdue(Integer preActualRepaidBreachOverdue) {
        this.preActualRepaidBreachOverdue = preActualRepaidBreachOverdue;
    }

    public Integer getPreActualRepaidBreachEarlySettle() {
        return preActualRepaidBreachEarlySettle;
    }

    public void setPreActualRepaidBreachEarlySettle(Integer preActualRepaidBreachEarlySettle) {
        this.preActualRepaidBreachEarlySettle = preActualRepaidBreachEarlySettle;
    }

    public Integer getPreActualRepaidFee() {
        return preActualRepaidFee;
    }

    public void setPreActualRepaidFee(Integer preActualRepaidFee) {
        this.preActualRepaidFee = preActualRepaidFee;
    }

    public Integer getPreActualRepaidTotalAmount() {
        return preActualRepaidTotalAmount;
    }

    public void setPreActualRepaidTotalAmount(Integer preActualRepaidTotalAmount) {
        this.preActualRepaidTotalAmount = preActualRepaidTotalAmount;
    }

    public String getPreLastPenaltyDate() {
        return preLastPenaltyDate;
    }

    public void setPreLastPenaltyDate(String preLastPenaltyDate) {
        this.preLastPenaltyDate = preLastPenaltyDate;
    }

    public String getPreLastInterestDate() {
        return preLastInterestDate;
    }

    public void setPreLastInterestDate(String preLastInterestDate) {
        this.preLastInterestDate = preLastInterestDate;
    }

    public String getPreLastActualRepaidDate() {
        return preLastActualRepaidDate;
    }

    public void setPreLastActualRepaidDate(String preLastActualRepaidDate) {
        this.preLastActualRepaidDate = preLastActualRepaidDate;
    }

    public String getPreReconState() {
        return preReconState;
    }

    public void setPreReconState(String preReconState) {
        this.preReconState = preReconState;
    }

    public String getPreDueLabel() {
        return preDueLabel;
    }

    public void setPreDueLabel(String preDueLabel) {
        this.preDueLabel = preDueLabel;
    }

    public String getPreActualLabel() {
        return preActualLabel;
    }

    public void setPreActualLabel(String preActualLabel) {
        this.preActualLabel = preActualLabel;
    }

    public Date getAgreedRepayDate() {
        return agreedRepayDate;
    }

    public void setAgreedRepayDate(Date agreedRepayDate) {
        this.agreedRepayDate = agreedRepayDate;
    }

    public Integer getGraceDays() {
        return graceDays;
    }

    public void setGraceDays(Integer graceDays) {
        this.graceDays = graceDays;
    }

    public Date getLatestRepayDate() {
        return latestRepayDate;
    }

    public void setLatestRepayDate(Date latestRepayDate) {
        this.latestRepayDate = latestRepayDate;
    }

    public Integer getHbStatus() {
        return hbStatus;
    }

    public void setHbStatus(Integer hbStatus) {
        this.hbStatus = hbStatus;
    }

    public Integer getFundStatus() {
        return fundStatus;
    }

    public void setFundStatus(Integer fundStatus) {
        this.fundStatus = fundStatus;
    }

    public Date getHbRepaidTime() {
        return hbRepaidTime;
    }

    public void setHbRepaidTime(Date hbRepaidTime) {
        this.hbRepaidTime = hbRepaidTime;
    }

    public Date getFundRepaidTime() {
        return fundRepaidTime;
    }

    public void setFundRepaidTime(Date fundRepaidTime) {
        this.fundRepaidTime = fundRepaidTime;
    }

    public Integer getAheadStatus() {
        return aheadStatus;
    }

    public void setAheadStatus(Integer aheadStatus) {
        this.aheadStatus = aheadStatus;
    }

    public String getRepayMode() {
        return repayMode;
    }

    public void setRepayMode(String repayMode) {
        this.repayMode = repayMode;
    }

    public Integer getFreePrincipal() {
        return freePrincipal;
    }

    public void setFreePrincipal(Integer freePrincipal) {
        this.freePrincipal = freePrincipal;
    }

    public Integer getFreeInterest() {
        return freeInterest;
    }

    public void setFreeInterest(Integer freeInterest) {
        this.freeInterest = freeInterest;
    }

    public Integer getFreeCharge() {
        return freeCharge;
    }

    public void setFreeCharge(Integer freeCharge) {
        this.freeCharge = freeCharge;
    }

    public Integer getFreeFee() {
        return freeFee;
    }

    public void setFreeFee(Integer freeFee) {
        this.freeFee = freeFee;
    }

    public Integer getFreeTotalAmount() {
        return freeTotalAmount;
    }

    public void setFreeTotalAmount(Integer freeTotalAmount) {
        this.freeTotalAmount = freeTotalAmount;
    }

    public Integer getDuePrincipal() {
        return duePrincipal;
    }

    public void setDuePrincipal(Integer duePrincipal) {
        this.duePrincipal = duePrincipal;
    }

    public Integer getDueInterest() {
        return dueInterest;
    }

    public void setDueInterest(Integer dueInterest) {
        this.dueInterest = dueInterest;
    }

    public Integer getDueCharge() {
        return dueCharge;
    }

    public void setDueCharge(Integer dueCharge) {
        this.dueCharge = dueCharge;
    }

    public Integer getDuePenalty() {
        return duePenalty;
    }

    public void setDuePenalty(Integer duePenalty) {
        this.duePenalty = duePenalty;
    }

    public Integer getDueBreachOverdue() {
        return dueBreachOverdue;
    }

    public void setDueBreachOverdue(Integer dueBreachOverdue) {
        this.dueBreachOverdue = dueBreachOverdue;
    }

    public Integer getDueBreachEarlySettle() {
        return dueBreachEarlySettle;
    }

    public void setDueBreachEarlySettle(Integer dueBreachEarlySettle) {
        this.dueBreachEarlySettle = dueBreachEarlySettle;
    }

    public Integer getDueFee() {
        return dueFee;
    }

    public void setDueFee(Integer dueFee) {
        this.dueFee = dueFee;
    }

    public Integer getDueReduAmount() {
        return dueReduAmount;
    }

    public void setDueReduAmount(Integer dueReduAmount) {
        this.dueReduAmount = dueReduAmount;
    }

    public Integer getDueTotalAmount() {
        return dueTotalAmount;
    }

    public void setDueTotalAmount(Integer dueTotalAmount) {
        this.dueTotalAmount = dueTotalAmount;
    }

    public Integer getRepaidPrincipal() {
        return repaidPrincipal;
    }

    public void setRepaidPrincipal(Integer repaidPrincipal) {
        this.repaidPrincipal = repaidPrincipal;
    }

    public Integer getRepaidInterest() {
        return repaidInterest;
    }

    public void setRepaidInterest(Integer repaidInterest) {
        this.repaidInterest = repaidInterest;
    }

    public Integer getRepaidCharge() {
        return repaidCharge;
    }

    public void setRepaidCharge(Integer repaidCharge) {
        this.repaidCharge = repaidCharge;
    }

    public Integer getRepaidPenalty() {
        return repaidPenalty;
    }

    public void setRepaidPenalty(Integer repaidPenalty) {
        this.repaidPenalty = repaidPenalty;
    }

    public Integer getRepaidBreachOverdue() {
        return repaidBreachOverdue;
    }

    public void setRepaidBreachOverdue(Integer repaidBreachOverdue) {
        this.repaidBreachOverdue = repaidBreachOverdue;
    }

    public Integer getRepaidBreachEarlySettle() {
        return repaidBreachEarlySettle;
    }

    public void setRepaidBreachEarlySettle(Integer repaidBreachEarlySettle) {
        this.repaidBreachEarlySettle = repaidBreachEarlySettle;
    }

    public Integer getRepaidFee() {
        return repaidFee;
    }

    public void setRepaidFee(Integer repaidFee) {
        this.repaidFee = repaidFee;
    }

    public Integer getRepaidTotalAmount() {
        return repaidTotalAmount;
    }

    public void setRepaidTotalAmount(Integer repaidTotalAmount) {
        this.repaidTotalAmount = repaidTotalAmount;
    }

    public Integer getUnpaidPrincipal() {
        return unpaidPrincipal;
    }

    public void setUnpaidPrincipal(Integer unpaidPrincipal) {
        this.unpaidPrincipal = unpaidPrincipal;
    }

    public Integer getUnpaidInterest() {
        return unpaidInterest;
    }

    public void setUnpaidInterest(Integer unpaidInterest) {
        this.unpaidInterest = unpaidInterest;
    }

    public Integer getUnpaidCharge() {
        return unpaidCharge;
    }

    public void setUnpaidCharge(Integer unpaidCharge) {
        this.unpaidCharge = unpaidCharge;
    }

    public Integer getUnpaidPenalty() {
        return unpaidPenalty;
    }

    public void setUnpaidPenalty(Integer unpaidPenalty) {
        this.unpaidPenalty = unpaidPenalty;
    }

    public Integer getUnpaidBreachOverdue() {
        return unpaidBreachOverdue;
    }

    public void setUnpaidBreachOverdue(Integer unpaidBreachOverdue) {
        this.unpaidBreachOverdue = unpaidBreachOverdue;
    }

    public Integer getUnpaidBreachEarlySettle() {
        return unpaidBreachEarlySettle;
    }

    public void setUnpaidBreachEarlySettle(Integer unpaidBreachEarlySettle) {
        this.unpaidBreachEarlySettle = unpaidBreachEarlySettle;
    }

    public Integer getUnpaidFee() {
        return unpaidFee;
    }

    public void setUnpaidFee(Integer unpaidFee) {
        this.unpaidFee = unpaidFee;
    }

    public Integer getUnpaidReduAmount() {
        return unpaidReduAmount;
    }

    public void setUnpaidReduAmount(Integer unpaidReduAmount) {
        this.unpaidReduAmount = unpaidReduAmount;
    }

    public Integer getUnpaidTotalAmount() {
        return unpaidTotalAmount;
    }

    public void setUnpaidTotalAmount(Integer unpaidTotalAmount) {
        this.unpaidTotalAmount = unpaidTotalAmount;
    }

    public Integer getActualRepaidPrincipal() {
        return actualRepaidPrincipal;
    }

    public void setActualRepaidPrincipal(Integer actualRepaidPrincipal) {
        this.actualRepaidPrincipal = actualRepaidPrincipal;
    }

    public Integer getActualRepaidInterest() {
        return actualRepaidInterest;
    }

    public void setActualRepaidInterest(Integer actualRepaidInterest) {
        this.actualRepaidInterest = actualRepaidInterest;
    }

    public Integer getActualRepaidCharge() {
        return actualRepaidCharge;
    }

    public void setActualRepaidCharge(Integer actualRepaidCharge) {
        this.actualRepaidCharge = actualRepaidCharge;
    }

    public Integer getActualRepaidPenalty() {
        return actualRepaidPenalty;
    }

    public void setActualRepaidPenalty(Integer actualRepaidPenalty) {
        this.actualRepaidPenalty = actualRepaidPenalty;
    }

    public Integer getActualRepaidBreachOverdue() {
        return actualRepaidBreachOverdue;
    }

    public void setActualRepaidBreachOverdue(Integer actualRepaidBreachOverdue) {
        this.actualRepaidBreachOverdue = actualRepaidBreachOverdue;
    }

    public Integer getActualRepaidBreachEarlySettle() {
        return actualRepaidBreachEarlySettle;
    }

    public void setActualRepaidBreachEarlySettle(Integer actualRepaidBreachEarlySettle) {
        this.actualRepaidBreachEarlySettle = actualRepaidBreachEarlySettle;
    }

    public Integer getActualRepaidFee() {
        return actualRepaidFee;
    }

    public void setActualRepaidFee(Integer actualRepaidFee) {
        this.actualRepaidFee = actualRepaidFee;
    }

    public Integer getActualRepaidTotalAmount() {
        return actualRepaidTotalAmount;
    }

    public void setActualRepaidTotalAmount(Integer actualRepaidTotalAmount) {
        this.actualRepaidTotalAmount = actualRepaidTotalAmount;
    }

    public String getLastPenaltyDate() {
        return lastPenaltyDate;
    }

    public void setLastPenaltyDate(String lastPenaltyDate) {
        this.lastPenaltyDate = lastPenaltyDate;
    }

    public String getLastInterestDate() {
        return lastInterestDate;
    }

    public void setLastInterestDate(String lastInterestDate) {
        this.lastInterestDate = lastInterestDate;
    }

    public String getLastActualRepaidDate() {
        return lastActualRepaidDate;
    }

    public void setLastActualRepaidDate(String lastActualRepaidDate) {
        this.lastActualRepaidDate = lastActualRepaidDate;
    }

    public String getReconState() {
        return reconState;
    }

    public void setReconState(String reconState) {
        this.reconState = reconState;
    }

    public String getDueLabel() {
        return dueLabel;
    }

    public void setDueLabel(String dueLabel) {
        this.dueLabel = dueLabel;
    }

    public String getActualLabel() {
        return actualLabel;
    }

    public void setActualLabel(String actualLabel) {
        this.actualLabel = actualLabel;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getRsv1() {
        return rsv1;
    }

    public void setRsv1(String rsv1) {
        this.rsv1 = rsv1;
    }

    public String getRsv2() {
        return rsv2;
    }

    public void setRsv2(String rsv2) {
        this.rsv2 = rsv2;
    }

    public String getRsv3() {
        return rsv3;
    }

    public void setRsv3(String rsv3) {
        this.rsv3 = rsv3;
    }

    public String getRsv4() {
        return rsv4;
    }

    public void setRsv4(String rsv4) {
        this.rsv4 = rsv4;
    }

    public String getRsv5() {
        return rsv5;
    }

    public void setRsv5(String rsv5) {
        this.rsv5 = rsv5;
    }

    public String getExtraContent() {
        return extraContent;
    }

    public void setExtraContent(String extraContent) {
        this.extraContent = extraContent;
    }

    public String getExtraComponent() {
        return extraComponent;
    }

    public void setExtraComponent(String extraComponent) {
        this.extraComponent = extraComponent;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTcStatus() {
        return tcStatus;
    }

    public void setTcStatus(String tcStatus) {
        this.tcStatus = tcStatus;
    }

    public Integer getStdVersion() {
        return stdVersion;
    }

    public void setStdVersion(Integer stdVersion) {
        this.stdVersion = stdVersion;
    }

    public Integer getShardNum() {
        return shardNum;
    }

    public void setShardNum(Integer shardNum) {
        this.shardNum = shardNum;
    }

    public FundWallEventEnum getFundWallEventEnum() {
        return fundWallEventEnum;
    }

    public void setFundWallEventEnum(FundWallEventEnum fundWallEventEnum) {
        this.fundWallEventEnum = fundWallEventEnum;
    }

    public Date getEventTime() {
        return eventTime;
    }

    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Date getOccurTime() {
        return occurTime;
    }

    public void setOccurTime(Date occurTime) {
        this.occurTime = occurTime;
    }
}
