package cn.caijiajia.accountingoperation.common.req.accountadjust;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

/**
 * date 2019/6/6
 * time 上午11:10
 *
 * @author lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("发起调账试算请求参数")
public class AccountAdjustTrialReq {

    @ApiModelProperty(value = "订单号",required = true)
    @NotBlank(message = "订单号不能为空！")
    private String stageOrderNo;

    @NotBlank(message = "调账方向不能为空！")
    @ApiModelProperty(value = "调账方向 增UP,减是DOWN",required = true)
    private String adjustDirection;

    /**
     * 调账维度：
     *      TRANSVERSE:横向|LONGITUDINAL:纵向
     */
//    @ApiModelProperty(value = "调账维度：TRANSVERSE:横向|LONGITUDINAL:纵向",required = true)
//    private String adjustDimension;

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

    @ApiModelProperty(value = "调整总手续费",required = true)
    @Min(0)
    private int totalAdjustFee;

    @ApiModelProperty(value = "调整总罚金",required = true)
    @Min(0)
    private int totalAdjustInterest;

    @ApiModelProperty(value = "调整总滞纳金",required = true)
    @Min(0)
    private int totalAdjustLateFee;

    @ApiModelProperty(value = "调整总提前结清手续费",required = true)
    @Min(0)
    private int totalAdjustEarlySettle;

    @ApiModelProperty(value = "调整总担保金",required = true)
    @Min(0)
    private int totalAdjustWarrantyFee;
}
