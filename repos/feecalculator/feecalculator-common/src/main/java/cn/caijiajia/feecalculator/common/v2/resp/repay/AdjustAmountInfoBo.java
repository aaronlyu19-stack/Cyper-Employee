package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yinjiaqi
 * @Date 2019/8/20 15:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdjustAmountInfoBo {

    @ApiModelProperty("成分本次试算传入的初始值")
    private int preValue;

    @ApiModelProperty("成分应收金额,计算后的金额")
    private int postValue;

    @ApiModelProperty("成分本次变动金额")
    private int changeValue;

    @ApiModelProperty("剩余金额初始值")
    private int preLeftValue;

    @ApiModelProperty("本次入账后成分剩余应还金额")
    private int postLeftValue;

    @ApiModelProperty("剩余金额变动值")
    private int changeLeftValue;

    @ApiModelProperty("优惠券调减金额")
    private int repayCouponDownValue;

    @ApiModelProperty("优惠券冲销金额")
    private int repayCouponReverseValue;

    @ApiModelProperty("本次试算前的返现金额")
    private Integer preRebateValue;

    @ApiModelProperty("本次试算后的返现金额")
    private Integer postRebateValue;

    @ApiModelProperty("本次试算的变动值")
    private Integer changeRebateValue;

    @ApiModelProperty("成分调减金额(负数表示调增)")
    private int reduceValue;

    @ApiModelProperty("成分实际还款入账金额")
    private int repayValue;

}
