package cn.caijiajia.lendengine.service.trial.resolver;

import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:05
 * @Description:
 */
@Data
public class TrialOutput {

    private List<StagePlanDom> stagePlans;
    private String feeType;
    private String feeRate;
    private BigDecimal customerIRR;
    private BigDecimal lendRateIRR;
    private String feeRateDsp;
    private Integer totalRepayAmount;
    private Integer totalLendAmount;
    private Integer totalFee;
    private Integer totalAmc;
    private Integer rewardAmount;
    private Integer totalWarrantyFee;
    private List<AssetBank> assetBanks;    //拆单结果

    /**
     * 原始利率
     */
    private BigDecimal originRate;

    /**
     * 风险利率
     */
    private BigDecimal riskIrr;

    /**
     * 费率区间
     */
    private String minFeeRate;
    private String maxFeeRate;
    /**
     * 总手续费区间
     */
    private Integer minTotalFee;
    private Integer maxTotalFee;
    //名义综合年化成本
    private BigDecimal nameAnnualFeeRate;
    //实际综合年化成本
    private BigDecimal realAnnualFeeRate;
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
    @ApiModelProperty("总服务费")
    private Integer totalMerchantFee;
    @ApiModelProperty("总利息")
    private Integer totalInterest;

    @ApiModelProperty("总额外费用")
    private Integer totalExtraFee;
    //*********为了保持统一小数start********
    private BigDecimal customerIRRPreposition;
    private BigDecimal lendRateIRRPreposition;
    @ApiModelProperty("资金成本-小数格式")
    private BigDecimal capitalIRRPreposition;
    @ApiModelProperty("按日反算年化-小数格式")
    private BigDecimal irrByDay;
    //*********为了保持统一小数end********
    @ApiModelProperty("借款使用天数")
    private Integer lendDays;

    @ApiModelProperty("扩展信息")
    private Map<String, Object> extendInfos;

    @ApiModelProperty("是否可以使用权益")
    private boolean canUseEquity;

    @ApiModelProperty("权益试算结果")
    private TrialOutput equityTrialOutput;

    @ApiModelProperty("总权益息差金额")
    private Integer totalCutEquityInterestFee;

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
    @ApiModelProperty("原始实际综合年化成本")
    private BigDecimal originalRealAnnualFeeRate;

    /**
     * 有权益时
     * 进行权益试算，那么该字段返回的是风险定价试算对应的首期应还金额
     * 进行非权益试算，那么该字段返回的是权益利率试算对应的首期应还金额
     */
    @ApiModelProperty("原始首期应还金额")
    private Integer originalFirstStageRepayAmt;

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
     * 原始年化利率(24试算灰度时为36利率)
     */
    @ApiModelProperty("原始实际综合年化成本")
    private BigDecimal tsOriginalRealAnnualFeeRate;

    /**
     * 权益面值
     */
    @ApiModelProperty("权益面值")
    private Integer benefitParValue;

    @ApiModelProperty("权益供应商全称")
    private String benefitSupplierFullName;

    @ApiModelProperty("权益客服电话")
    private String benefitSupplierCustomerServiceLine;

    @ApiModelProperty("轻资产资金模式 BENEFIT：权益模式 AMC：AMC模式 NORMAL：正常模式")
    private String loanFundMode;

    public TrialOutput(List<StagePlanDom> stagePlans) {
        this.stagePlans = stagePlans;
    }

    public TrialOutput() {
    }

    public void aggTotal() {
        totalRepayAmount = 0;
        totalLendAmount = 0;
        totalFee = 0;
        totalWarrantyFee = 0;

        if (stagePlans == null)
            return;

        for (StagePlanDom dom : stagePlans) {
            totalRepayAmount = totalRepayAmount + dom.getRepayAmount();
            totalLendAmount = totalLendAmount + dom.getLendAmount();
            totalFee = totalFee + dom.getFee();
            totalWarrantyFee = totalWarrantyFee + dom.getWarrantyFee();
        }
    }
}
