package cn.caijiajia.feecalculator.common.v2.req.loan;

import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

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
public class LoanExtraFeeTrialReq {

    @ApiModelProperty("uid")
    @NotEmpty(message = "uid 不能够为空")
    private String uid;

    @ApiModelProperty("切线")
    @NotNull(message = "切线 cutPoint 不能够为空 0.2399样式")
    private BigDecimal cutPoint;

    @ApiModelProperty("原始试算响应")
    @NotNull(message = "原始试算响应 origTrialResult 不能够为空")
    private LoanTrialResp origTrialResult;

}
