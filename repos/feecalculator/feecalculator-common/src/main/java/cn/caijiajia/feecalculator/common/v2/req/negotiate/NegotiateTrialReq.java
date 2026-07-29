package cn.caijiajia.feecalculator.common.v2.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author 1+7
 * @date 2023/11/23 下午3:42
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateTrialReq {

    @ApiModelProperty("uid")
    @NotBlank(message = "uid 不能够为空")
    private String uid;

    @ApiModelProperty("请求流水号")
    private String bizSerial;

    @ApiModelProperty("协商还款申请金额")
    @NotNull(message = "negotiateApplyAmount 不能够为空")
    private Integer negotiateApplyAmount;

    @ApiModelProperty("协商还款分期数")
    @NotNull(message = "negotiateStage 不能够为空")
    private Integer negotiateStage;

    @ApiModelProperty("协商还款后首期还款日")
    @NotNull(message = "firstRepaymentDate 不能够为空")
    private Date firstRepaymentDate;
}
