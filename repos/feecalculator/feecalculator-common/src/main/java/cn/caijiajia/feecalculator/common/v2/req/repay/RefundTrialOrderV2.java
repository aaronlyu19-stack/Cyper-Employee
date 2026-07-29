package cn.caijiajia.feecalculator.common.v2.req.repay;

import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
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
public class RefundTrialOrderV2 {

    @ApiModelProperty("订单号")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("产品代码")
    @NotNull
    private String productCd;

    @ApiModelProperty("是否是账期制")
    private Boolean isBill;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.RefundCalcMethod
     */
    @ApiModelProperty("退款计算方式")
    private String refundCalcMethod;

    @ApiModelProperty("资方")
    @NotNull
    private String bank;

    @ApiModelProperty("资金包")
    @NotNull
    private String assetId;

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

    @ApiModelProperty("已退金额")
    private Integer refundedAmount;

    @ApiModelProperty("原始分期明细")
    @NotNull(message = "原始分期明细不能为空")
    private List<RepayStagePlanBo> originalStagePlans;

    @ApiModelProperty("试算版本")
    private CalculatorVersionEnum calculatorVersion;

    @ApiModelProperty("订单结清相关配置")
    private SettleConfigs settleConfigs;



}
