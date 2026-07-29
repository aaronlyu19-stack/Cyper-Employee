package cn.caijiajia.feecalculator.common.req.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @author zhangxin
 * @date 2019-07-16 17:35
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdjustComponentDetail {

    @NotNull
    @ApiModelProperty("调账方向，DOWN:调减；UP：调增")
    private DirectionEnum direction;

    @NotNull
    @ApiModelProperty("调整成分")
    private ComponentsEnum components;

    @NotNull
    @ApiModelProperty("调整金额")
    private Integer amount;
}
