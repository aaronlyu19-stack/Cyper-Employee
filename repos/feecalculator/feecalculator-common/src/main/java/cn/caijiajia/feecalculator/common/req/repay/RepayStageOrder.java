package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @author lujie
 * @desc:还款试算请求参数-订单明细
 * @date 2019-07-08 16:59:52
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("还款试算请求参数-订单明细")
public class RepayStageOrder {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("提前结清")
    private Boolean earlySettle;

    @ApiModelProperty("用户号")
    private String uid;


    @ApiModelProperty("资方类型")
    private String bank;

    @ApiModelProperty("分期明细")
    private List<RepayStagePlan> repayStagePlans;

    @ApiModelProperty("订单金额调整列表(银行提供，银行收取)")
    private Map<ComponentsEnum, Integer> adjustedComponents;
}
