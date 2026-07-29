package cn.caijiajia.feecalculator.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhangxin
 * @Date 2020/6/12 15:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayReserveAmountInfoBo {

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

    @ApiModelProperty("成分冲销金额")
    private int repayReserveValue;

}
