package cn.caijiajia.feecalculator.common.req.adjust.order;

import cn.caijiajia.feecalculator.common.bo.AdjustPlanInfoBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangxin
 * @date 2019-09-04 17:53
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdjustOrderReq {

    @NotNull
    @ApiModelProperty("订单号")
    private String orderNo;

    @NotNull
    @Valid
    @ApiModelProperty("原始分期信息")
    private List<AdjustPlanInfoBo> planInfos;

    @NotNull
    @ApiModelProperty("订单调整后的总金额")
    private Integer orderTotalAmount;

    @NotNull
    @ApiModelProperty("调整成分")
    private List<ComponentsEnum> components;


}
