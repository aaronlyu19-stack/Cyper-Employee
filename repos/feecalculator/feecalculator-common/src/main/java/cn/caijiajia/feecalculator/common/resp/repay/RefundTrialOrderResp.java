package cn.caijiajia.feecalculator.common.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;

/**
 * @author zhangxin
 * @date 2019-12-10 13:35
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RefundTrialOrderResp {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("不贯穿逾期退款金额")
    private Integer notThroughInterestRefundAmount;

    @ApiModelProperty("贯穿逾期退款金额")
    private Integer throughInterestRefundAmount;

    @ApiModelProperty("订单总可收金额（贯穿罚息）")
    private Integer maxLimitAmt;

    @ApiModelProperty("订单实际收益IRR(按日反算)")
    private BigDecimal orderSettleRate;
}
