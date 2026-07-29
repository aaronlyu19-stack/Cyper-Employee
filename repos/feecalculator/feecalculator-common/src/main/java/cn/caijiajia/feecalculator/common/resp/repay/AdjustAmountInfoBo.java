package cn.caijiajia.feecalculator.common.resp.repay;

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

    @ApiModelProperty("本次试算前的初始值")
    private int preValue;

    @ApiModelProperty("本次试算后的初始值")
    private int postValue;

    @ApiModelProperty("本次试算初始值变动值")
    private int changeValue;

    @ApiModelProperty("本次试算前的剩余应还金额")
    private int preLeftValue;

    @ApiModelProperty("本次试算后的剩余应还金额")
    private int postLeftValue;

    @ApiModelProperty("本次试算的变动值")
    private int changeLeftValue;

    @ApiModelProperty("优惠券调减金额(优惠券抵扣场景)")
    private int repayCouponDownValue;

    /**
     * 废弃，优惠券撤销仍然使用字段：repayCouponDownValue，负数
     */
    @ApiModelProperty("优惠券冲销金额,优惠券撤销场景,暂未使用")
    @Deprecated
    private int repayCouponReverseValue;

    @ApiModelProperty("本次试算前的返现金额")
    private int preRebateValue;

    @ApiModelProperty("本次试算后的返现金额")
    private int postRebateValue;

    @ApiModelProperty("本次试算的变动值")
    private int changeRebateValue;

    @ApiModelProperty("成分调减金额(负数表示调增),目前只有提前结清场景减免(大地除外)")
    private int reduceValue;

    @ApiModelProperty("成分实际还款入账金额")
    private int repayValue;


    public boolean empty(){
        return preValue == 0 && postValue == 0 && changeValue ==0
            && preLeftValue ==0 && postLeftValue ==0 && changeLeftValue ==0
            && repayCouponDownValue ==0 && repayCouponReverseValue ==0
            && preRebateValue ==0 && postRebateValue == 0 && changeRebateValue ==0 && reduceValue ==0 && repayValue == 0;
    }

    public boolean adjEmpty(){
        return changeValue ==0 && changeLeftValue ==0
                && repayCouponDownValue ==0 && repayCouponReverseValue ==0
                && changeRebateValue ==0 && reduceValue ==0 && repayValue == 0;
    }

}
