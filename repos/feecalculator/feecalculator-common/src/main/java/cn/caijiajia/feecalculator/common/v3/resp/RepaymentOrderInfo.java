package cn.caijiajia.feecalculator.common.v3.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/30 17:08
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class RepaymentOrderInfo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("账期")
    private String billCycle;

    @ApiModelProperty("试算后订单总应还金额")
    private Integer amount;

    @ApiModelProperty("试算后订单剩余应还金额")
    private Integer leftAmount;

    @ApiModelProperty("试算订单总还款金额")
    private Integer repayAmount;

    @ApiModelProperty("订单总调减金额（不包含优惠券减免金额）")
    private Integer reduceValue;

    @ApiModelProperty("分期入账明细")
    private List<RepaymentPlanInfo> repaymentPlanInfos;

}
