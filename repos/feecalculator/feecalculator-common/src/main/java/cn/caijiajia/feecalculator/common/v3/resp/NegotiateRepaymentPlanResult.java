package cn.caijiajia.feecalculator.common.v3.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author 1+7
 * @date 2023/11/23 下午4:19
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NegotiateRepaymentPlanResult {

    @ApiModelProperty("分期号")
    private Integer stageNo;

    @ApiModelProperty("应还金额")
    private Integer amount;

    @ApiModelProperty("剩余未还金额")
    private Integer leftAmount;

    @ApiModelProperty("累计已还金额")
    private Integer repayAmount;

    @ApiModelProperty("分期还款状态")
    private String planStatus;
}
