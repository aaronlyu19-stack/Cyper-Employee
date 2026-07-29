package cn.caijiajia.hbloandeal.bo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
public class OrderInfo {
    private List<PlanInfo> planInfoList;
    private String accountNo;
    private String bank;
    private String businessType;
    private Integer exceedDay;
    private String exceedStatus;
    private BigDecimal feeRate;
    private String feeType;
    private BigDecimal interestRate;
    private BigDecimal lateFeeRate;
    private String lendCardId;
    private String lendStatus;
    private String cusOrderNo;
    private String orderNo;
    private Integer principal;
    private Integer stage;
    private String uid;
    private String loanApplyAuditStatus;
    private Integer leftAmount;
    private Integer exceedAmount;
    private Integer leftFee;
    private Integer leftPrincipal;
    private Integer leftLateFee;
    private Integer leftInterest;
    private Date lendTime;
    private Date createdAt;
    private String goodsOrderId;
    /**
     * 订单实际年化费率
     */
    private BigDecimal annualFeeRate;
    /**
     * 借款时的用户年化费率
     * 值为 null 时和说明,和订单实际年化费率相等
     * @see #annualFeeRate
     */
    private BigDecimal originAnnualFeeRate;


    @Setter
 @Getter
    @NoArgsConstructor
    public static class PlanInfo {
        private String stagePlanNo;
        private String exceedStatus;
        private Integer fee;
        private Integer interest;
        private Integer lateFee;
        private String lendStatus;
        private Integer principal;
        private Date repaidAt;
        private Date repaymentDate;
        private Integer amount;
        private Integer stageNo;
        private Integer leftPrincipal;
        private Integer leftFee;
        private Integer leftInterest;
        private Integer leftLateFee;
        private Integer leftAmount;
        private String deductType;
    }

}
