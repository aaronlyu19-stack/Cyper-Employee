package cn.caijiajia.feecalculator.common.v2.bo;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 轻资产试算借据信息
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class LightAssetTrialLoanInfo {

    @NotNull(message = "totalStage 不能够为空")
    private Integer totalStage;

    @ApiModelProperty("用户年化定价(资方返回)")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("借款本金")
    private Integer principal;

    @ApiModelProperty("总利息")
    private Integer totalInterest;

    @ApiModelProperty("总担保费")
    private Integer totalWarrantyFee;

    @ApiModelProperty("总服务费")
    private Integer totalMerchantFee;

    @ApiModelProperty("总AMC费")
    private Integer totalAmcFee;


    @ApiModelProperty("总金额")
    private Integer totalAmount;

    @ApiModelProperty("降息金额")
    private Integer totalCutInterestRates;

    @ApiModelProperty("试算分期")
    private List<TrialPlanLightAssetDetail> trialStagePlans;

    /**
     * 权利模式
     * Y: 权益模式
     * N: 非权益模式
     */
    @ApiModelProperty("权益模式")
    private String equitySelected;

    //资金模式
    @ApiModelProperty(value = "资金模式")
    private String loanFundMode;

    /**
     * 扩展字段
     * @see cn.caijiajia.feecalculator.common.v2.bo.LightTrialExtInfo
     */
    private JSONObject ext;

}