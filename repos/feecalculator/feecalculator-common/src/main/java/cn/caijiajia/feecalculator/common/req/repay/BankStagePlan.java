package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-04-26 14:07
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BankStagePlan {

    @ApiModelProperty("分期计划号")
    private String stagePlanNo;

    @ApiModelProperty("分期数")
    private Integer stageNo;

    @ApiModelProperty("分期成分金额")
    private Map<ComponentsEnum, ComponentAmount>  componentAmountMap;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComponentAmount {

        @ApiModelProperty("成分金额")
        private Integer amount;

        @ApiModelProperty("成分剩余金额")
        private Integer leftAmount;

        @ApiModelProperty("成分还款金额，资方还款试算结果列表传入")
        private Integer repayAmount;
    }
}
