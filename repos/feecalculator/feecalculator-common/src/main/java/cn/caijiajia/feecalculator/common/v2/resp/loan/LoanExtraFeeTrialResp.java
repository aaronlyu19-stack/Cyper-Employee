package cn.caijiajia.feecalculator.common.v2.resp.loan;

import cn.caijiajia.feecalculator.common.v2.bo.ExtraTrialPlan;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/10/20 1:43 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanExtraFeeTrialResp {

    @NotNull(message = "totalStage 不能够为空")
    private Integer totalStage;

    @ApiModelProperty("借款本金")
    private Integer principal;

    @ApiModelProperty("总利息")
    private Integer totalInterest;

    @ApiModelProperty("总担保费")
    private Integer totalWarrantyFee;

    @ApiModelProperty("总担保费")
    private Integer totalExtraFee;

    @ApiModelProperty("总金额")
    private Integer totalAmount;

    @ApiModelProperty("总抵扣金额;优惠券的总抵扣金额")
    private Integer discountAmount;

    @ApiModelProperty("试算分期")
    private List<ExtraTrialPlan> trialStagePlans;
}
