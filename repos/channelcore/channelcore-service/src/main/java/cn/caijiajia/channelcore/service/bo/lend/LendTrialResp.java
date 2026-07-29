package cn.caijiajia.channelcore.service.bo.lend;

import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendTrialResp {
	/** 利息(金额) **/
    private Integer fee;
    /** 月利率 **/
    private Double feeRate;
    private String feeType;
    /** 资方Code **/
    private String assetBank;
    /** 年化利率 **/
    private BigDecimal customerIRR;
    /**
     * 总还款金额（含手续费）
     */
    private Integer totalRepayAmount;
    /**
     * 总借款金额
     */
    private Integer totalLendAmount;

    /**
     * 总AMC费
     */
    private Integer totalAmcFee;

    //正向计算费率
    private BigDecimal actualAnnualFeeRate;

    //反向计算费率
    private BigDecimal realAnnualFeeRate;

    private List<PlanResp> planResps;

    //总本金
    private Integer totalPrincipal;

    //总利息
    private Integer totalFee;

    //总保费
    private Integer totalWarrantyFee;

    /**
     * 资金成本利率(保费切割点)
     */
    private BigDecimal capitalIRRPreposition;

    //总分期
    private Integer totalStage;

    /**
     * 渠道权益
     */
    private EquityLendTrialVO equityLendTrialInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanResp {

        private Integer amount;
        private Integer fee;
        private Integer principal;
        private Long repaymentDate;
        private Integer period;
        /**
         * 保费
         */
        private Integer warrantyFee;
        /**
         * 优惠券减免的金额
         */
        private Integer preferential;

        /**
         * 资产管理咨询费
         */
        private Integer amcFee;
        /**
         * 原始资产管理咨询费
         */
        private Integer originalAmcFee;
        /**
         * 优惠券减免资产管理咨询费
         */
        private Integer couponAmcFee;
    }

}

