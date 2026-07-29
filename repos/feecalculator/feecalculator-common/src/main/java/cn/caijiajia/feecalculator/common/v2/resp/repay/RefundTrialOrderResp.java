package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @author zhangxin
 * @date 2019-12-10 13:35
 */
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

    @ApiModelProperty("应退款金额")
    private Integer refundAmount;

    @ApiModelProperty("是否需要退款")
    private Boolean refundFlag;

    @ApiModelProperty("退款下线")
    private Integer minRefundLimit;

    @ApiModelProperty("退款规则")
    private String refundRule;

    @ApiModelProperty("退款挡板")
    private BigDecimal fundFeeRateLimit;
}
