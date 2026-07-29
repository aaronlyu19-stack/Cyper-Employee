package cn.caijiajia.feecalculator.common.v2.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendingTrialResp {

    /**
     * 优惠券的总抵扣金额
     */
    private Integer discountAmount;

    /**
     * 分期明细
     */
    private List<LendPlanTrial> trialPlans;


    /**
     * 出账日(账单制订单)
     */
    private Date outAccountDate;

    /**
     * 还款日(账单制订单)
     */
    private Date repaymentDate;

    /**
     * 实际用于计算的年化
     */
    private BigDecimal calculationIRR;

    /**
     * 月手续费费率
     */
    private BigDecimal monthFeeRate;

    //应还总金额
    private Integer totalAmount;
    //总本金
    private Integer principal;
    //总利息
    private Integer fee;
    // 总期数
    private Integer totalStage;

    // 轻资产月手续费率
    private String feeRateDsp;



    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendPlanTrial {

        /**
         * 实际本金
         */
        private Integer principal;

        /**
         * 原始本金(优惠券抵用前)
         */
        private Integer originalPrincipal;

        /**
         * 实际手续费
         */
        private Integer fee;

        /**
         * 原始手续费(优惠券抵用前)
         */
        private Integer originalFee;

        /**
         * 实际保费
         */
        private Integer warrantyFee;

        /**
         * 原始保费(优惠券抵用前)
         */
        private Integer originalWarrantyFee;

        /**
         * 总金额
         */
        private Integer totalAmount;

        /**
         * 期数
         */
        private Integer stageNo;

        /**
         * 应还日期
         */
        private Date repaymentDate;
    }
}

