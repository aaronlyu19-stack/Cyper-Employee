package cn.caijiajia.feecalculator.common.v3.resp;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.constant.RepayTxnModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-30 10:30
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class RepaymentOrderResult {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    @ApiModelProperty("还款模式")
    private RepayTxnModel repayTxnModel;

    @ApiModelProperty("结息日期")
    private Date settleFeeDate;

    @ApiModelProperty("订单总还款金额")
    private Integer repayAmount;

    @ApiModelProperty("优惠券调减金额")
    private Integer couponReduceValue;

    @ApiModelProperty("订单应返现总金额")
    private Integer rebateValue;

    /**
     * 当期重算分期计划场景
     *
     * 2。 灵活还款
     * 3。 提前还当期按日计息
     */
    @ApiModelProperty(name = "是否重算分期计划")
    private boolean recalculateStagePlan;

    @ApiModelProperty("应退款金额")
    private Integer refundAmount = 0;

    @ApiModelProperty("订单结清挡板金额（贯穿罚息）")
    private Integer orderLimitAmt;

    @ApiModelProperty("订单结清实收费率（按日反算）")
    private BigDecimal orderSettleRate;

    @ApiModelProperty("实还总本金")
    private Integer realTotPrincipal;

    @ApiModelProperty("实还总利息")
    private Integer realTotFee;

    @ApiModelProperty("实还总担保费")
    private Integer realTotWarrantyFee;

    @ApiModelProperty("实还总资产管理咨询费")
    private Integer realTotAmcFee;

    @ApiModelProperty("实还总提前结清手续费")
    private Integer realTotEarlySettleFee;

    @ApiModelProperty("实还总滞纳金")
    private Integer realTotLateFee;

    @ApiModelProperty("实还总罚息")
    private Integer realTotInterest;

    @ApiModelProperty("实还总服务费")
    private Integer realTotMerchantFee;

    @ApiModelProperty("实还总复利")
    private Integer realTotCompoundInterest;

    @ApiModelProperty("订单是否是提前结清")
    private EarlySettleTypeEnum earlySettleType;

    @ApiModelProperty("分期详情")
    private List<RepaymentPlanResult> repaymentPlanResults;

    /**
     * @see  cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum
     */
    @ApiModelProperty("本次还款订单回灌类型")
    private String rechargeType;

    @ApiModelProperty("协商还款分期详情")
    List<NegotiateRepaymentPlanResult> negotiatePlanResults;

}
