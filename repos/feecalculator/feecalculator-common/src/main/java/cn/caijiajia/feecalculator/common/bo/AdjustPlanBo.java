package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-05-15 10:40
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdjustPlanBo {

    @ApiModelProperty("分期计划号")
    @NotNull(message = "分期计划号不能为空")
    private String stagePlanNo;

    @ApiModelProperty("分期数")
    @NotNull(message = "分期数不能为空")
    private Integer stageNo;

    @ApiModelProperty("分期成分金额")
    @NotNull(message = "成分金额不能为空")
    private Map<ComponentsEnum, ComponentAmount> componentAmountMap;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComponentAmount {

        @ApiModelProperty("成分应收金额")
        private Integer amount;

        @ApiModelProperty("成分剩余金额")
        private Integer leftAmount;
    }
}
