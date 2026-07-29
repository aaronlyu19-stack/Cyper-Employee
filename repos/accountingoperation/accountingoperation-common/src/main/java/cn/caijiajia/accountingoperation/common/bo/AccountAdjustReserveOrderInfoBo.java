package cn.caijiajia.accountingoperation.common.bo;


import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountAdjustReserveOrderInfoBo {

    @ApiModelProperty(value = "订单号", required = true)
    @NotBlank(message = "订单号不能为空！")
    private String stageOrderNo;

    @ApiModelProperty(value = "剩余应还本金", required = true)
    @Min(0)
    private int totalLeftPrincipal;

    @ApiModelProperty(value = "剩余应还利息", required = true)
    @Min(0)
    private int totalLeftFee;

    @ApiModelProperty(value = "剩余应还罚息", required = true)
    @Min(0)
    private int totalLeftInterest;

    @ApiModelProperty(value = "剩余应还滞纳金", required = true)
    @Min(0)
    private int totalLeftLateFee;

    @ApiModelProperty(value = "剩余应还担保金", required = true)
    @Min(0)
    private int totalLeftWarrantyFee;

    @ApiModelProperty(value = "剩余应还资产管理咨询费", required = true)
    @Min(0)
    private int totalLeftAmcFee;

    @ApiModelProperty(value = "剩余应还提前结清手续费", required = true)
    @Min(0)
    private int totalLeftEarlySettle;

    @ApiModelProperty(value = "调整后总手续费", required = true)
    @Min(0)
    private int totalAdjustAfterFee;

    @ApiModelProperty(value = "调整后总罚金", required = true)
    @Min(0)
    private int totalAdjustAfterInterest;

    @ApiModelProperty(value = "调整后总滞纳金", required = true)
    @Min(0)
    private int totalAdjustAfterLateFee;

    @ApiModelProperty(value = "调整后总提前结清手续费", required = true)
    @Min(0)
    private int totalAdjustAfterEarlySettle;

    @ApiModelProperty(value = "调整后总担保金", required = true)
    @Min(0)
    private int totalAdjustAfterWarrantyFee;

    @ApiModelProperty(value = "调整后总资产管理咨询费", required = true)
    @Min(0)
    private int totalAdjustAfterAmcFee;

    @ApiModelProperty(value = "调整的分期信息", required = true)
    @NotEmpty(message = "调整的分期不能为空！！")
    private List<AccountAdjustPlanInfoDto> planInfos;

}
