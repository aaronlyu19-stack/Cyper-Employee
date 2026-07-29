package cn.caijiajia.feecalculator.common.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author zhangxin
 * @date 2020-06-12 13:57
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayAmountInfoBo {

    @ApiModelProperty("成分当前金额")
    @NotNull(message = "成分当前金额不能为空")
    private Integer amount;

    @ApiModelProperty("成分当前剩余金额")
    @NotNull(message = "成分当前剩余金额不能为空")
    private Integer leftAmount;

    @ApiModelProperty("成分还款金额")
    @NotNull(message = "成分还款金额不能为空")
    private Integer repayValue;



}
