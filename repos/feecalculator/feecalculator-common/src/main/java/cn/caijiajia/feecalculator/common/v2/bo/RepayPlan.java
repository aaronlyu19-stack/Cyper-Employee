package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhangxin
 * @date 2020-10-29 10:14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RepayPlan {

    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    private String stagePlanNo;

    @ApiModelProperty("当前分期数")
    @NotNull(message = "当前分期数不能为空")
    private Integer stageNo;
}
