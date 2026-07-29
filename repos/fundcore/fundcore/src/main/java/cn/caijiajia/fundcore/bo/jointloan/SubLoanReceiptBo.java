package cn.caijiajia.fundcore.bo.jointloan;

import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 联合贷子借据信息BO
 *
 * @author 黄士民
 * @date 2025/5/21 10:41
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubLoanReceiptBo {

    /**
     * 联合贷子资方
     */
    private String subFund;

    /**
     * 联合贷子资金包
     */
    private String subAssetId;

    /**
     * 联合贷子借据号
     */
    private String subLoanReceiptNo;

    /**
     * 联合贷子订单号
     */
    private String subStageOrderNo;

    /**
     * 联合贷子资方实际放款金额
     */
    private Integer subLoanActualLoanAmount;

    /**
     * 联合贷子资方应放款金额
     */
    private Integer subLoanDueLoanAmount;

    /**
     * 联合贷子资方资金成本
     */
    private BigDecimal subFundInterestRate;

    /**
     * 联合贷子资方授信编号
     */
    private String creditApplyNo;

    /**
     * 联合贷子资方用户编号
     */
    private String creditNo;

    /**
     * 联合贷额度分组
     */
    private String shareGroup;

    /**
     * 联合贷子资方出资比例
     */
    private BigDecimal loanRatio;

    /**
     * 子借据还款计划
     */
    private List<SubLoanRepayPlan> subLoanRepayPlans;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubLoanRepayPlan {

        /**
         * 子借据号
         */
        private String subLoanReceiptNo;

        /**
         * 联合贷子订单分期号
         */
        private String subStagePlanNo;

        /**
         * 还款期号
         */
        private Integer stageNo;

        /**
         * 总期数
         */
        private Integer totalStage;

        /**
         * 还款日期
         */
        private Date repayDate;

        /**
         * 本金
         */
        private Integer principal;

        /**
         * 利息
         */
        private Integer interest;

        /**
         * 总金额
         */
        private Integer totalAmount;

        /**
         * 资方
         */
        private String fund;

        /**
         * 手续费
         */
        private Integer fee;

        /**
         * 借据号
         */
        private String loanNo;

        /**
         * 罚息
         */
        private Integer damageFee;

        /**
         * 应还违约金（提前结清）
         */
        private Integer breachEarlySettle;

        /**
         * 当期实还总金额
         */
        private Integer paidAmount;

        /**
         * 当期剩余应还金额
         */
        private Integer remainAmount;

        /**
         * 当期的贷款状态
         */
        private BankPlanStatusEnum currentStatus;

        /**
         * 还款成功时间
         */
        private Date repaySuccessDate;

        /**
         * 担保费
         */
        private Integer warrantyFee;

        /**
         * 应还减免
         */
        private Integer reduAmount;

        /**
         * 应还违约金（逾期）
         */
        private Integer overFee;
    }

}
