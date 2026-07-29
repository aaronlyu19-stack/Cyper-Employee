package cn.caijiajia.feecalculator.common.v2.resp.loan;

import cn.caijiajia.feecalculator.common.v2.bo.LightAssetTrialLoanInfo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class LoanTrialLightAssetResp {

    @ApiModelProperty("uid")
    private String uid;

    @Deprecated
    @ApiModelProperty("用户年化定价(资方返回)")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("放款银行;试算放款银行")
    private String bank;

    @ApiModelProperty("放款银行;资产id")
    private String assetId;

    @NotNull(message = "totalStage 不能够为空")
    private Integer totalStage;

    @ApiModelProperty("借款日期")
    private Date lendDate;

    @Deprecated
    @ApiModelProperty("借款本金")
    private Integer principal;

    @Deprecated
    @ApiModelProperty("总利息")
    private Integer totalInterest;

    @Deprecated
    @ApiModelProperty("总担保费")
    private Integer totalWarrantyFee;

    @Deprecated
    @ApiModelProperty("总金额")
    private Integer totalAmount;

    @Deprecated
    @ApiModelProperty("降息金额")
    private Integer totalCutInterestRates;

    @Deprecated
    @ApiModelProperty("利率描述")
    private String feeRateDsp;

    @Deprecated
    @ApiModelProperty("试算分期")
    private List<TrialPlanLightAssetDetail> trialStagePlans;

    @Deprecated
    @ApiModelProperty("总服务费")
    private Integer totalMerchantFee;

    //资金模式
    @ApiModelProperty(value = "资金模式")
    private String loanFundMode;

    /**
     * 常规试算结果
     */
    @ApiModelProperty("常规试算结果")
    private LightAssetTrialLoanInfo normalTrialInfo;

    /**
     * 权益试算结果
     */
    @ApiModelProperty("权益试算结果")
    private LightAssetTrialLoanInfo equityTrialInfo;

    /**
     * AMC试算结果
     */
    @ApiModelProperty("AMC试算结果")
    private LightAssetTrialLoanInfo amcTrialInfo;


}