package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.feecalculator.common.constant.AdjustTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-05-15 10:28
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdjustTrialOrderBo {

    @ApiModelProperty("订单号")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("调账类型")
    @NotNull(message = "调账类型不能为空")
    private AdjustTypeEnum adjustTypeEnum;

    @ApiModelProperty("原始分期信息")
    @NotEmpty(message = "原始分期信息不能为空")
    @Valid
    private List<AdjustPlanBo> originalPlan;

    @ApiModelProperty("调整后的分期信息")
    private List<AdjustPlanBo> finalPlan;

}
