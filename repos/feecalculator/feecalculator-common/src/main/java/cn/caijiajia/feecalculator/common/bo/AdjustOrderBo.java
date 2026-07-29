package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhangxin
 * @date 2019-12-18 11:03
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdjustOrderBo {

    @NotNull
    @ApiModelProperty("订单信息")
    private String orderNo;

    @NotNull
    @ApiModelProperty("订单本金")
    private Integer principal;

    @NotNull
    @ApiModelProperty("订单实际年化")
    private BigDecimal annualFeeRate;

    @NotNull
    @ApiModelProperty("需要调整的分期的原始信息")
    private List<AdjustPlanInfoBo> planInfoBoList;

    @NotNull
    @ApiModelProperty("调整成分")
    private List<ComponentsEnum> components;


}
