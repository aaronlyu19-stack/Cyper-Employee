package cn.caijiajia.feecalculator.common.v2.req.repay;

import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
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
 * @author yinjiaqi
 * @Date 2019/8/29 21:18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RepayTrialOrderV2 {

    @ApiModelProperty("订单号")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("产品代码")
    @NotNull(message = "产品代码不能为空")
    private String productCd;

    @ApiModelProperty("子产品代码")
    @NotNull
    private String productSubCd;

    @ApiModelProperty("资方")
    @NotNull(message = "资方不能为空")
    private String bank;

    @ApiModelProperty("资金包")
    @NotNull(message = "资金包不能为空")
    private String assetId;

    @ApiModelProperty("账期")
    private String billCycle;

    @ApiModelProperty("对客年化率")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("资金利率")
    private BigDecimal capitalIrr;

    @ApiModelProperty("还款金额计算规则,外部不传时自己读资金配置中心")
    private RepayTrialConfigsV2 repayTrialConfig;

    @ApiModelProperty("订单起息日")
    private Date firstInterestDate;

    @ApiModelProperty("待还分期明细")
    @NotEmpty(message = "待还分期明细不能为空")
    @Valid
    private List<RepayTrialPlan> repayStagePlans;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    @ApiModelProperty("订单本金")
    private Integer principal;

    @ApiModelProperty("原始分期明细")
    private List<RepayStagePlanBo> originalStagePlans;

    @ApiModelProperty("回灌试算时，传入资方试算的分期计划，传入成分还款金额")
    private List<BankStagePlan> bankRepayTrialPlans;

    @ApiModelProperty("还款提交时查询的资方分期计划，传入应收、剩余金额")
    private List<BankStagePlan> preBankPlans;

    @ApiModelProperty("资方入账成分明细，传入成分还款金额")
    private List<BankStagePlan> bankRepayPlans;

    @ApiModelProperty("回灌试算时，传入资方入账后的分期计划")
    private List<BankStagePlan> bankStagePlans;

    @ApiModelProperty("试算版本")
    private CalculatorVersionEnum calculatorVersion;

    @ApiModelProperty("订单结清相关配置")
    private SettleConfigs settleConfigs;

}
