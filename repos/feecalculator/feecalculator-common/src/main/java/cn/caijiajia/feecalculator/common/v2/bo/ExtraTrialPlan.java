package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/10/20 1:53 PM
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ExtraTrialPlan {

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("本金")
    private Integer principal;

    @ApiModelProperty("实际利息")
    private Integer interest;

    @ApiModelProperty("原始利息")
    private Integer originalInterest;

    @ApiModelProperty("优惠券减免利息")
    private Integer couponInterest;

    @ApiModelProperty("保费")
    private Integer warrantyFee;

    @ApiModelProperty("原始保费")
    private Integer originalWarrantyFee;

    @ApiModelProperty("优惠券减免保费")
    private Integer couponWarrantyFee;

    @ApiModelProperty("额外费用")
    private Integer extraFee;

    @ApiModelProperty("原始额外费用")
    private Integer originalExtraFee;

    @ApiModelProperty("优惠券减免额外费用")
    private Integer couponExtraFee;

    @ApiModelProperty("总应还金额")
    private Integer totalAmount;

    @ApiModelProperty("原始总应还金额")
    private Integer originalTotalAmount;

    public Integer getTotalAmount(){
        return IntegerUtil.add(principal, interest, warrantyFee, extraFee);
    }

    public Integer getOriginalTotalAmount(){
        return IntegerUtil.add(principal, originalInterest, originalWarrantyFee, originalExtraFee);
    }
}
