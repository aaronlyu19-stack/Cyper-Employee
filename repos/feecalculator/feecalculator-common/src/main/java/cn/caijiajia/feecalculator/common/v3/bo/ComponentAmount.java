package cn.caijiajia.feecalculator.common.v3.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author zhangxin
 * @date 2020-11-26 16:40
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ComponentAmount {

    @ApiModelProperty("成分金额")
    private Integer amount;

    @ApiModelProperty("成分剩余金额")
    private Integer leftAmount;

    @ApiModelProperty("应返现金额")
    private Integer schdTotRebateAmt;

    @ApiModelProperty("未返现金额")
    private Integer leftRebateAmt;
}
