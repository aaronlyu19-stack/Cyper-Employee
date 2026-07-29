package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2019-12-10 11:35
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefundTrialOrder {

    @ApiModelProperty("订单号")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("是否是账期制")
    private Boolean isBill;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.RefundCalcMethod
     */
    @ApiModelProperty("退款计算方式")
    private String refundCalcMethod;

    @ApiModelProperty("对客年化率-借款费率")
    @NotNull(message = "对客年化率不能为空")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("风险费率-用户原始费率")
    private BigDecimal riskIntRate;

    @ApiModelProperty("资金成本")
    private BigDecimal fundRate;

    @ApiModelProperty("罚息利率")
    private BigDecimal penRate;

    @ApiModelProperty("订单起息日")
    @NotNull(message = "订单起息日不能为空")
    private Date firstInterestDate;

    @ApiModelProperty("订单结清日期，即订单最后一笔扣款单生成的日期")
    @NotNull(message = "订单结清日期不能为空")
    private Date repayDate;

    @ApiModelProperty("总期数")
    @NotNull(message = "总期数不能为空")
    private Integer totalStage;

    @ApiModelProperty("订单本金")
    @NotNull(message = "订单本金不能为空")
    private Integer principal;

    @ApiModelProperty("原始分期明细")
    @NotNull(message = "原始分期明细不能为空")
    private List<OrdersInfo.PlanInfo> originalStagePlans;

    @ApiModelProperty("挡板费率,退款配置，从资金配置中心取")
    @NotNull(message = "挡板费率不能为空")
    private BigDecimal fundFeeRateLimit;

    @ApiModelProperty("已退金额")
    private Integer refundedAmount;

    @ApiModelProperty("挡板类型")
    private LoanCalcType loanCalcType;


}
