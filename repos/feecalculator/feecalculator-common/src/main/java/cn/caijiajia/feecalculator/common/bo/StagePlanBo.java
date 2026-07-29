package cn.caijiajia.feecalculator.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @author zhangxin
 * @date 2019-09-20 13:42
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StagePlanBo {

    @ApiModelProperty("分期本金")
    @NotNull
    private Integer principal;

    @ApiModelProperty("分期手续费")
    @NotNull
    private Integer fee;

    @ApiModelProperty("分期保费，无保费传0")
    private Integer warrantyFee;

    @ApiModelProperty("分期AMC费用")
    private Integer amcFee;
}
