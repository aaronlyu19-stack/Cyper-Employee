package cn.caijiajia.lendengine.service.loantrial.dto.resp;

import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.caijiajia.productconfig.common.bo.Coupon;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 费率相关字段格式：例：36%取值：0.36
 *
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeLoanTrialResp {

    @NotNull(message = "产品 不能够为空")
    @ApiModelProperty("产品")
    private String productCd;

    @NotNull(message = "用户年化定价不能为空")
    @ApiModelProperty("用户年化定价")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("借款最终期利率")
    private BigDecimal actualFeeRate;

    @ApiModelProperty("借款最终年化利率")
    private BigDecimal actualAnnualFeeRate;

    @ApiModelProperty("试算返回实际年化费率【反算】非调用反算接口")
    private BigDecimal feeRealAnnualFeeRate;

    @ApiModelProperty("放款银行;试算放款银行")
    private String bank;

    @ApiModelProperty("放款银行;资产id")
    private String assetId;

    @ApiModelProperty("资金成本")
    private BigDecimal capitalIRR;

    @NotNull(message = "totalStage 不能够为空")
    private Integer totalStage;

    @ApiModelProperty("优惠券")
    private Coupon coupon;

    @ApiModelProperty("借款本金")
    private Integer principal;

    @ApiModelProperty("借款本金(试算提交金额)")
    private Integer applyPrincipal;

    @ApiModelProperty("营销减免本金")
    private Integer reducePrincipal;

    @ApiModelProperty("总利息")
    private Integer totalInterest;

    @ApiModelProperty("总担保费")
    private Integer totalWarrantyFee;

    @ApiModelProperty("总Amc费")
    private Integer totalAmcFee;

    @ApiModelProperty("总金额")
    private Integer totalAmount;

    @ApiModelProperty("总抵扣金额;优惠券的总抵扣金额")
    private Integer discountAmount;

    @ApiModelProperty("总调整金额")
    private Integer adjustAmount;

    @ApiModelProperty("借贷配置信息")
    private LoanConfigs loanConfigs;

    @ApiModelProperty("试算分期")
    private List<TrialStagePlanForTrialResp> trialStagePlanForTrialRespList;

    @ApiModelProperty("降息金额")
    private Integer totalCutInterestRates;

    @ApiModelProperty("总权益息差金额")
    private Integer totalCutEquityInterestRates;

    @ApiModelProperty("按日反算年化")
    private BigDecimal irrByDay;

    @ApiModelProperty("借款使用天数")
    private Integer lendDays;

    @ApiModelProperty("总额外费用")
    private Integer totalExtraFee;

}
