package cn.caijiajia.channelcore.difference.jingdong.entity.webvo;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepaymentPlan {
    private String paymentPeriod;
    private String interestStartTime;
    private String interestEndTime;
    private String repaymentDate;
    private Integer totalAmount;
    private Integer principalAmount;
    private Integer interestAmount;
    private Integer punishAmount;
    private Integer liquidatedDamages;
    private Integer repeatInterest;
    private Integer guaranteeAmt;
    //已还还款计划相关字段
    /**
     * INIT 未到还款日
     * OVERDUE 已逾期
     * PARTPAY 部分还款
     * PAID 已还款
     */
    private String paymentStatus;
    private String repaymentRealTime;
    private Integer repaymentRealAmount;
    private Integer principalRealAmount;
    private Integer interestRealAmount;
    private Integer poundageRealAmount;
    private Integer realLiquidatedDamages;
    private Integer punishRealAmount;
    private Integer realGuaranteeAmt;
    private String overdueDays;
    private Integer amount;
    //还款计划相关字段
    private String repaymentAvailable;

}