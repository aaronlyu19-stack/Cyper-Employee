package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveAccountAdjustSaveReq {

    @ApiModelProperty(value = "订单号",required = true)
    @NotBlank(message = "订单号不能为空！")
    private String stageOrderNo;

    @NotBlank(message = "调整方向不能为空！")
    @ApiModelProperty(value = "调整方向 UP,DOWN",required = true)
    private String adjustDirection;

    @NotBlank(message = "调整类型不能为空！")
    @ApiModelProperty(value = "调整类型",required = true)
    private String adjustType;

    @NotBlank(message = "调整原因不能为空！")
    @ApiModelProperty(value = "调整原因",required = true)
    private String adjustReason;

    @ApiModelProperty(value = "剩余应还利息",required = true)
    @Min(0)
    private int totalLeftFee;

    @ApiModelProperty(value = "剩余应还罚息",required = true)
    @Min(0)
    private int totalLeftInterest;

    @ApiModelProperty(value = "剩余应还滞纳金",required = true)
    @Min(0)
    private int totalLeftLateFee;

    @ApiModelProperty(value = "剩余应还担保金",required = true)
    @Min(0)
    private int totalLeftWarrantyFee;

    @ApiModelProperty(value = "剩余应还提前结清手续费",required = true)
    @Min(0)
    private int totalLeftEarlySettle;

}
