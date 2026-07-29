package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-10-29 10:10
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OrderOriginalPlan {

    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    private String stagePlanNo;

    @ApiModelProperty("当前分期数")
    @NotNull(message = "当前分期数不能为空")
    private Integer stageNo;

    @ApiModelProperty("分期应还日期")
    @NotNull(message = "分期应还日期不能为空")
    private Date repaymentDate;

    @ApiModelProperty("分期成分金额")
    @NotNull(message = "分期成分金额不能为空")
    Map<ComponentsEnum, ComponentAmount> componentAmountMap;

}
