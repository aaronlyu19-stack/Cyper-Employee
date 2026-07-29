package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 算费借款试算结果业务对象
 *
 * @author liuchenglong
 * @date 2025-06-25 16:21
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class FeeCalculatorLoanTrialResultBO {

    /**
     * 请求流水号
     */
    private String reqSerial;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 产品
     */
    private String productCd;

    /**
     * bizFlow流水号
     */
    private String bizSerial;

    /**
     * 用户年化定价
     */
    private BigDecimal annualFeeRate;

    /**
     * 借款最终期利率
     */
    private BigDecimal actualFeeRate;

    /**
     * 借款最终年化利率【正算】
     */
    private BigDecimal actualAnnualFeeRate;

    /**
     * 实际年化费率【反算】
     */
    private BigDecimal realAnnualFeeRate;

    /**
     * 放款银行;试算放款银行
     */
    private String bank;

    /**
     * 放款银行;资产id
     */
    private String assetId;

    /**
     * 资金成本
     */
    private BigDecimal capitalIRR;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 借款日期
     */
    private Date lendDate;

    /**
     * 借款本金
     */
    private Integer principal;

    /**
     * 借款本金(试算提交金额)
     */
    private Integer applyPrincipal;

    /**
     * 营销减免本金
     */
    private Integer reducePrincipal;

    /**
     * 总利息
     */
    private Integer totalInterest;

    /**
     * 总担保费
     */
    private Integer totalWarrantyFee;

    /**
     * 总金额
     */
    private Integer totalAmount;

    /**
     * 总抵扣金额;优惠券的总抵扣金额
     */
    private Integer discountAmount;

    /**
     * 总应返现金额
     */
    private Integer schdTotRebateAmount;

    /**
     * 总调整金额
     */
    private Integer adjustAmount;

    /**
     * 借款使用天数
     */
    private Integer lendDays;

    /**
     * 按日反算年化
     */
    private BigDecimal irrByDay;

    /**
     * 试算分期
     */
    private List<TrialStagePlan> trialStagePlans;

    /**
     * 试算分期子成分
     */
    private List<SubTrialStagePlan> subTrialStagePlans;

    /**
     * 降息金额
     */
    private Integer totalCutInterestRates;

    /**
     * 试算分期
     */
    @Getter
    @Setter
    @ToString
    public static class TrialStagePlan {
        /**
         * 本金
         */
        private Integer principal;

        /**
         * 原始本金
         */
        private Integer originalPrincipal;

        /**
         * 优惠券减免本金
         */
        private Integer couponPrincipal;

        /**
         * 需返现本金
         */
        private Integer schdTotRebatePrincipal;

        /**
         * 调整减免本金
         */
        private Integer adjustPrincipal;

        /**
         * 实际利息
         */
        private Integer interest;

        /**
         * 原始利息
         */
        private Integer originalInterest;

        /**
         * 优惠券减免利息
         */
        private Integer couponInterest;

        /**
         * 需返现利息
         */
        private Integer schdTotRebateInterest;

        /**
         * 调整减免利息
         */
        private Integer adjustInterest;

        /**
         * 保费
         */
        private Integer warrantyFee;

        /**
         * 原始保费
         */
        private Integer originalWarrantyFee;

        /**
         * 优惠券减免保费
         */
        private Integer couponWarrantyFee;

        /**
         * 需返现担保费
         */
        private Integer schdTotRebateWarrantyFee;

        /**
         * 调整减免保费
         */
        private Integer adjustWarrantyFee;

        /**
         * 总应还金额
         */
        private Integer totalAmount;

        /**
         * 原始总应还金额
         */
        private Integer originalTotalAmount;

        public Integer getTotalAmount() {
            return IntegerUtil.add(principal, interest, warrantyFee);
        }

        public Integer getOriginalTotalAmount() {
            return IntegerUtil.add(originalPrincipal, originalInterest, originalWarrantyFee);
        }


        /**
         * 期数
         */
        private Integer stageNo;

        /**
         * 分期应还款日
         */
        private Date repaymentDate;

        /**
         * 降息金额
         */
        private Integer cutInterestRates;

        /**
         * 获取当前分期应还金额-去除返现金额后
         *
         * @return 当期金额
         */
        public Integer getCurrentPlanAmountWithRebate() {
            return IntegerUtil.add(getTotalAmount(), -schdTotRebatePrincipal, -schdTotRebateInterest, -schdTotRebateWarrantyFee);

        }
    }

    /**
     * 分期子成分
     */
    @Getter
    @Setter
    @ToString
    public static class SubTrialStagePlan {
        /**
         * 期数
         */
        private Integer stageNo;

        /**
         * 原始应还子担保费-切点以内
         */
        private Integer origSchdGuarFeeIn;
        /**
         * 应还子担保费-切点以内
         */
        private Integer schdTotalGuarFeeIn;
        /**
         * 优惠券减免子担保费-切点以内
         */
        private Integer coupGuarFeeIn;
        /**
         * 调减子担保费-切点以内
         */
        private Integer adjGuarFeeIn;

        /**
         * 原始应还子担保费-切点以外
         */
        private Integer origSchdGuarFeeOut;
        /**
         * 应还子担保费-切点以外
         */
        private Integer schdTotalGuarFeeOut;
        /**
         * 优惠券减免子担保费-切点以外
         */
        private Integer coupGuarFeeOut;
        /**
         * 调减子担保费-切点以外
         */
        private Integer adjGuarFeeOut;
    }
}
