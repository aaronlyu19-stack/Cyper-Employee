package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author zfl
 * @date 2022/12/16 16:43
 * 还款后订单终态信息
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentLoanResult {

    @ApiModelProperty("订单号")
    private String billNo;

    @ApiModelProperty("订单结清挡板金额（贯穿罚息）")
    private Integer orderLimitAmt;

    @ApiModelProperty("订单结清实收费率")
    private BigDecimal orderSettleRate;

    @ApiModelProperty("退款金额(试算结果)")
    private Integer refundAmount;

    /**
     * 当期重算分期计划场景
     *
     * 2。 灵活还款
     * 3。 提前还当期按日计息
     */
    @ApiModelProperty(name = "是否重算分期计划")
    private boolean recalculateStagePlan;
}
