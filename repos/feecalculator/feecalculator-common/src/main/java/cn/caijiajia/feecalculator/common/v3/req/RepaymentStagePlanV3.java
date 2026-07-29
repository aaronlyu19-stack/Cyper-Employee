package cn.caijiajia.feecalculator.common.v3.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhangxin
 * @date 2020-11-26 16:42
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepaymentStagePlanV3 {

    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    private String stagePlanNo;

    @ApiModelProperty("当前分期数")
    @NotNull(message = "当前分期数不能为空")
    private Integer stageNo;
}
