package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.LendTrailBo;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 10:25
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款试算响应")
public class LendSchemeTrailResp extends LendengineBaseResp {
    /**
     * 还款计划列表
     */
    @ApiModelProperty(value = "还款计划列表")
    private List<RepayPlanBo> repayPlans;
    /**
     * 总还款金额（含手续费）
     */
    @ApiModelProperty(value = "总还款金额（含手续费）")
    private Integer totalRepayAmount;
    /**
     * 总借款金额
     */
    @ApiModelProperty(value = "总借款金额")
    private Integer totalLendAmount;

    /**
     * 总保费
     */
    @ApiModelProperty(value = "总保费")
    private Integer totalWarrantyFee;

    /**
     * 总AMC费
     */
    @ApiModelProperty(value = "总AMC费")
    private Integer totalAmcFee;
    /**
     * 总手续费
     */
    @ApiModelProperty(value = "总手续费")
    private Integer totalFee;

    /**
     * 总额外费用
     */
    @ApiModelProperty("总额外费用")
    private Integer totalExtraFee;
    /**
     * 费率
     */
    @ApiModelProperty(value = "费率")
    private String feeRate;
    /**
     * 费率类型
     */
    @ApiModelProperty(value = "费率类型")
    private String feeType;
    /**
     * 客户层年化费率「仅重资产会返回该值」
     * 用 customerIRRPreposition 替代
     */
    @Deprecated
    @ApiModelProperty(value = "客户层年化费率「仅重资产会返回该值」\n" +
            "用 customerIRRPreposition 替代")
    private BigDecimal customerIRR;
    /**
     * 实际试算的年化费率「仅重资产会返回该值」
     * 用lendRateIRRPreposition替代
     */
    @Deprecated
    @ApiModelProperty(value = "实际试算的年化费率「仅重资产会返回该值」\n" +
            "用lendRateIRRPreposition替代")
    private BigDecimal lendRateIRR;
    /**
     * 费率描述，某些轻资产方会返回此信息
     */
    @ApiModelProperty(value = "费率描述，某些轻资产方会返回此信息")
    private String feeRateDsp;


    /**
     * 费率区间(主要用于TT_NO_CREDIT)
     */
    @ApiModelProperty(value = "费率区间(主要用于TT_NO_CREDIT)")
    private String minFeeRate;
    @ApiModelProperty(value = "费率区间(主要用于TT_NO_CREDIT)")
    private String maxFeeRate;

    /**
     * 总手续费区间(主要用于TT_NO_CREDIT)
     */
    @ApiModelProperty(value = "总手续费区间(主要用于TT_NO_CREDIT)")
    private Integer minTotalFee;
    @ApiModelProperty(value = "总手续费区间(主要用于TT_NO_CREDIT)")
    private Integer maxTotalFee;

    //资方列表
    @ApiModelProperty(value = "资方列表")
    private List<AssetBank> assetBanks;

    //名义综合年化成本
    @ApiModelProperty(value = "名义综合年化成本")
    private BigDecimal nameAnnualFeeRate;
    //实际综合年化成本
    @ApiModelProperty(value = "实际综合年化成本")
    private BigDecimal realAnnualFeeRate;

    // 原始年化
    @ApiModelProperty(value = "原始年化")
    private BigDecimal originFeeRate;

    @ApiModelProperty("借款本金(试算提交金额)")
    private Integer applyPrincipal;
    @ApiModelProperty("营销减免本金")
    private Integer reducePrincipal;
    @ApiModelProperty("总抵扣金额;优惠券的总抵扣金额")
    private Integer discountAmount;
    @ApiModelProperty("借款最终年化利率")
    private BigDecimal actualAnnualFeeRate;

    @ApiModelProperty("降息总金额（如果有优惠券，包含了优惠券优惠金额）")
    private Integer totalCutInterestAmount;

    @ApiModelProperty("权益息差金额")
    private Integer totalCutEquityInterestRates;

    /**
     * 有权益时
     * 进行权益试算，那么该字段返回的是风险定价试算对应的年化利率(正算)
     * 进行非权益试算，那么该字段返回的是权益利率试算对应的年化利率(正算)
     */
    @ApiModelProperty("原始实际综合年化成本")
    private BigDecimal originalActualAnnualFeeRate;


    /**
     * 有权益时
     * 进行权益试算，那么该字段返回的是风险定价试算对应的年化利率(反算)
     * 进行非权益试算，那么该字段返回的是权益利率试算对应的年化利率(反算)
     */
    private BigDecimal originalRealAnnualFeeRate;

    /**
     * 有权益时
     * 进行权益试算，那么该字段返回的是风险定价试算对应的首期应还金额
     * 进行非权益试算，那么该字段返回的是权益利率试算对应的首期应还金额
     */
    @ApiModelProperty("原始首期应还金额")
    private Integer originalFirstStageRepayAmt;

    @ApiModelProperty("总服务费")
    private Integer totalMerchantFee;

    @ApiModelProperty("总利息")
    private Integer totalInterest;


    //*********为了保持统一小数start********
    @ApiModelProperty("客户层年化费率-统一小数格式")
    private BigDecimal customerIRRPreposition;
    @ApiModelProperty("实际年化费率-统一小数格式")
    private BigDecimal lendRateIRRPreposition;
    @ApiModelProperty("资金成本-小数格式")
    private BigDecimal capitalIRRPreposition;
    @ApiModelProperty("按日反算年化-小数格式")
    private BigDecimal irrByDay;
    @ApiModelProperty("风险定价-取pricing")
    private BigDecimal riskPricing;
    //*********为了保持统一小数end********
    @ApiModelProperty("借款使用天数")
    private Integer lendDays;

    @ApiModelProperty("试算结果")
    private LendTrailBo lendTrailBo;

    @ApiModelProperty("权益试算结果")
    private LendTrailBo equityLendTrailBo;

    @ApiModelProperty("是否支持权益(轻资产)")
    private Boolean canUseEquity;

    /**
     * 24试算灰度
     */
    @ApiModelProperty("24试算灰度")
    private Boolean twentyFourTrialGray;

    /**
     * 24试算利率
     */
    @ApiModelProperty("24试算利率")
    private BigDecimal twentyFourTrialRate;

    /**
     * 36利率原始年化利率
     */
    @ApiModelProperty("36原始实际综合年化成本")
    private BigDecimal tsOriginalRealAnnualFeeRate;

    @ApiModelProperty("资金模式")
    private String loanFundMode;

}
