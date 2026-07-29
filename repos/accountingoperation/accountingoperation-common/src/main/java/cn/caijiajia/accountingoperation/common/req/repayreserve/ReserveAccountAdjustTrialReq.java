package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveAccountAdjustTrialReq {
    @ApiModelProperty(value = "订单号",required = true)
    @NotBlank(message = "订单号不能为空！")
    private String stageOrderNo;

    /**
     * 分期列表
     */
    private List<String> planNoList;

    @NotBlank(message = "调账方向不能为空！")
    @ApiModelProperty(value = "调账方向 增UP,减是DOWN",required = true)
    private String adjustDirection;

    /**
     * 调账维度： TRANSVERSE:横向|LONGITUDINAL:纵向，
     *  线下还款四期需求上线后，没有横向调账，后端会重新设置值默认：LONGITUDINAL:纵向
     */
    @NotBlank(message = "调账维度不能为空！")
    @ApiModelProperty(value = "调账维度：TRANSVERSE:横向|LONGITUDINAL:纵向",required = true)
    private String adjustDimension;

    @NotBlank(message = "调整分类不能为空！")
    @ApiModelProperty(value = "调整分类", required = true)
    private String adjustType;

    @NotBlank(message = "调账原因不能为空！")
    @ApiModelProperty(value = "调账原因",required = true)
    private String  adjustReason;

    @ApiModelProperty(value = "调整总金额",required = true)
    @Min(1)
    private int totalAmount;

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

    @ApiModelProperty(value = "剩余应还资产管理咨询费", required = true)
    @Min(0)
    private int totalLeftAmcFee;

    @ApiModelProperty(value = "剩余应还提前结清手续费",required = true)
    @Min(0)
    private int totalLeftEarlySettle;

}
