package cn.caijiajia.feecalculator.common.req.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class AdjustSubComponentDetail {

    @NotNull
    @ApiModelProperty("调账方向，DOWN:调减；UP：调增")
    private DirectionEnum direction;

    @NotNull
    @ApiModelProperty("调整成分")
    private SubComponentsEnum subComponents;

    @NotNull
    @ApiModelProperty("调整金额")
    private Integer amount;
}
