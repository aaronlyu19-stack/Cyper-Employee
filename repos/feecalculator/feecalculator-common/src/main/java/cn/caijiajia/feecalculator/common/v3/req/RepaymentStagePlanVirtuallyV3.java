package cn.caijiajia.feecalculator.common.v3.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepaymentStagePlanVirtuallyV3 {

    @ApiModelProperty("分期号")
    private String stagePlanNo;
    @ApiModelProperty("分期")
    private Integer stageNo;
    @ApiModelProperty("还款日期")
    private Date repaymentDate;
    @ApiModelProperty("本金")
    private Integer principal;
    @ApiModelProperty("利息")
    private Integer fee;
    @ApiModelProperty("保费")
    private Integer warrantyFee;
    @ApiModelProperty("资产管理咨询费")
    private Integer amcFee;

    @ApiModelProperty("优惠利息")
    private Integer couponFee;
    @ApiModelProperty("优惠保费")
    private Integer couponWarrantyFee;
    @ApiModelProperty("优惠资产管理咨询费")
    private Integer couponAmcFee;
    @ApiModelProperty("返现利息")
    private Integer rebateFee;
    @ApiModelProperty("返现保费")
    private Integer rebateWarrantyFee;
    @ApiModelProperty("返现资产管理咨询费")
    private Integer rebateAmcFee;

    @ApiModelProperty("切点内保费")
    private Integer warrantyFeeIn=0;
    @ApiModelProperty("切点外保费")
    private Integer warrantyFeeOut=0;

    @ApiModelProperty("切点内优惠保费")
    private Integer couponWarrantyFeeIn;
    @ApiModelProperty("切点外优惠保费")
    private Integer couponWarrantyFeeOut;

}
