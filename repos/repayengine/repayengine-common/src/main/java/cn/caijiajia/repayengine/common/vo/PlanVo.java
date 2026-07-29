package cn.caijiajia.repayengine.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanVo {
    private String uid;
    private String stagePlanNo;
    private String orderNo;
    private String accountNo;
    private Integer leftAmount;
    private String status;
    private String exceedStatus;
    private Date repaymentDate;
    private Integer stageNo;
    private Integer stageTotal;
    private Integer leftPrincipal;
    private Integer leftInterest;
    private Integer leftLateFee;
    private Integer leftFee;
    private Integer principle;
    private Integer fee;
    private Integer cooperatorFee;
    private Integer selfFee;
    private Integer interest;
    private Integer cooperatorInterest;
    private Integer selfInterest;
    private Integer lateFee;
    private Integer cooperatorLateFee;
    private Integer selfLateFee;
    private Date repaidAt;
    private String transLogId;
    private Date lastDeductAt;
    private Boolean aheadRepay;
    private Date createdAt;
    private Date updatedAt;
    private String deductType;
    private Integer cutDayAmount;
    private Integer amount;
    private Integer cutDayPrincipal;
    private Integer cutDayFee;
    private Integer cutDayLateFee;
    private Integer cutDayInterest;
    private Integer calFeePrincipal;
    private Integer cutDayCalFeePrincipal;
    private Date lastCalInterestDate;
    private Integer cutDayLeftPrincipal;
    private Integer cutDayLeftFee;
    private Integer cutDayLeftLateFee;
    private Integer cutDayLeftInterest;
    private Integer cutDayLeftAmount;
    private String compensationStatus;
    private Integer leftCooperatorFee;
    private Integer cutDayCooperatorFee;
    private Integer cutDayLeftCooperatorFee;
    private Integer leftSelfFee;
    private Integer cutDaySelfFee;
    private Integer cutDayLeftSelfFee;
    private String identificationNo;
    private String name;
    private BigDecimal overDueFeeRateMonth;
    private String bank;
    private String businessType;
    private Integer leftMerchantFee;
    private Integer leftWithdrawCashFee;
    private Integer leftPrePaymentFee;
    private Integer warrantyFee;
    private Integer leftWarrantyFee;
    /**
     * 提前结清手续费
     */
    private Integer earlySettleFee;
    private Boolean isEarlySettle;
    private Date firstInterestDate;
}
