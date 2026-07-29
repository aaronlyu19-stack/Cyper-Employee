package cn.caijiajia.feecalculator.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-06-12 14:20
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("还款冲销信息")
public class ReserveOrderBo {

    @ApiModelProperty("借据号")
    private String billNo;

    @ApiModelProperty("账期")
    private String stmtNo;

    @ApiModelProperty("订单总还款冲销金额")
    private Integer repayAmount;

    @ApiModelProperty("还款冲销分期明细")
    private List<ReservePlanBo> incomePlanRevokeTrial;

    @ApiModelProperty("还款冲销分期明细")
    private List<ReserveNegotiatePlanBo> negotiatePlanBos;
}
