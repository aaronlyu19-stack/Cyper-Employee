package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-10-29 10:01
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BankIncomeTrialOrder {

    @ApiModelProperty("订单号")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("资方")
    @NotNull(message = "资方不能为空")
    private String bank;

    @ApiModelProperty("资金包")
    @NotNull(message = "资金包不能为空")
    private String assetId;

    @ApiModelProperty("订单年化")
    @NotNull(message = "订单年化不能为空")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("订单起息日")
    @NotNull(message = "订单起息日不能为空")
    private Date firstInterestDate;

    @ApiModelProperty("总期数")
    @NotNull(message = "订单总期数不能为空")
    private Integer totalStage;

    @ApiModelProperty("订单本金")
    @NotNull(message = "订单本金不能为空")
    private Integer principal;

    @ApiModelProperty("还款分期信息")
    @NotNull(message = "还款分期不能为空")
    @Valid
    private List<RepayPlan> repayPlans;

    @ApiModelProperty("订单原始分期信息")
    @NotEmpty(message = "订单原始分期不能为空")
    @Valid
    private List<OrderOriginalPlan> originalPlans;


}
