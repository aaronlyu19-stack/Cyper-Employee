package cn.caijiajia.channelcore.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 *放款
 */
@Getter
@Setter
public class TrialStagePlanVO {

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("还款日")
    private Date repaymentDate;

    @ApiModelProperty("应还总金额")
    private Integer amount;

    @ApiModelProperty("应还本金")
    private Integer principle;

    @ApiModelProperty("应还利息")
    private Integer interest;

    @ApiModelProperty("应还保费")
    private Integer warrantyFee;

    @ApiModelProperty("优惠利息")
    private Integer couponInterest;

    @ApiModelProperty("优惠保费")
    private Integer couponWarrantyFee;

    @ApiModelProperty("调整本金")
    private Integer adjustPrinciple;

    @ApiModelProperty("调整利息")
    private Integer adjustInterest;

    @ApiModelProperty("调整保费")
    private Integer adjustWarrantyFee;
}
