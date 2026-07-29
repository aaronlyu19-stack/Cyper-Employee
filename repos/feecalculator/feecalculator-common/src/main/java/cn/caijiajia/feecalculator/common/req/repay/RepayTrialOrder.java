package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.feecalculator.common.bo.RepayTrialConfigs;
import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author yinjiaqi
 * @Date 2019/8/29 21:18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RepayTrialOrder {

    @ApiModelProperty("订单号")
    @NotNull
    private String orderNo;

    @ApiModelProperty("账期")
    private String billCycle;

    @ApiModelProperty("对客年化率")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("资金成本")
    private BigDecimal capitalIrr;

    @ApiModelProperty("还款金额计算规则")
    private RepayTrialConfigs repayTrialConfigs;

    @ApiModelProperty("提前结清计算规则")
    private String earlySettleFeeRule;

    @ApiModelProperty("资金方收费上线")
    private BigDecimal highestIrr;

    @ApiModelProperty("资方提前结清收取金额明细")
    private BankEarlySettleInfo bankEarlySettleInfo;

    @ApiModelProperty("提前结清判断规则")
    private EarlySettleJudgeTypeEnum earlySettleJudgeType;

    @ApiModelProperty("订单起息日")
    private Date firstInterestDate;

    @ApiModelProperty("放款使用优惠券类型")
    private CouponTypeEnum couponTypeEnum;

    @ApiModelProperty("待还分期明细")
    @NotEmpty
    @Valid
    private List<RepayTrialPlan> repayStagePlans;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    @ApiModelProperty("订单本金")
    private Integer principal;

    /**
     * 还享花优惠券老逻辑，此字段为空
     */
    @ApiModelProperty("原始分期明细")
    private List<OrdersInfo.PlanInfo> originalStagePlans;

    @ApiModelProperty("回灌试算时，传入资方试算的分期计划，传入成分还款金额")
    private List<BankStagePlan> bankRepayTrialPlans;

    @ApiModelProperty("还款提交时查询的资方分期计划，传入应收、剩余金额")
    private List<BankStagePlan> preBankPlans;

    @ApiModelProperty("资方入账成分明细，传入成分还款金额")
    private List<BankStagePlan> bankRepayPlans;

    @ApiModelProperty("回灌试算时，传入资方入账后的分期计划")
    private List<BankStagePlan> bankStagePlans;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BankEarlySettleInfo {

        @ApiModelProperty("资方提前结清")
        private Boolean bankEarlySettle;

        @ApiModelProperty("资方提前结清收取金额")
        private Map<ComponentsEnum, Integer> bankAdjustedComponents;
    }

}
