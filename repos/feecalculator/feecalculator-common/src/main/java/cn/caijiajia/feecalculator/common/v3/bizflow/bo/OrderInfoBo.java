package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.NegotiateRepaymentStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.req.OrderExtInfoByScene;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-11-26 16:23
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("订单信息")
public class OrderInfoBo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("对客年化率-借款费率")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("风险费率-原始费率")
    private BigDecimal riskFeeRate;

    @ApiModelProperty("订单起息日")
    private Date firstInterestDate;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    /**
     * 原始hold账标识，取自loancore
     * HOLD：资方hold账标识，只要订单曾经hold过账，标记就会一直记成存在
     */
    @ApiModelProperty("原始hold账标识")
    private String origFundTag;

    /**
     * 还款场景下订单扩展信息
     */
    @ApiModelProperty("订单扩展信息")
    private Map<RepaySceneEnum, OrderExtInfoByScene> repaySceneExtInfoMap;

    /**
     * 后续废弃，改用字段：repaySceneExtInfoMap
     * 本次还款实际hold标识，结合loancore数据与本次还款情况计算得出
     * HOLD：资方hold账标识，只要订单曾经hold过账，标记就会一直记成存在
     */
    @ApiModelProperty("hold账标识")
    private String fundTag;

    @ApiModelProperty("是否还享花订单")
    private boolean isBill;

    @ApiModelProperty("订单本金")
    private Integer principal;

    @ApiModelProperty("还款分期")
    private List<String> repayStagePlanNos;

    @ApiModelProperty("还款相关计算规则,外部不传时内部查询")
    private OrderConfigsBo repayTrialOrderConfigs;

    /**
     * 每次还款场景试算后会修改本字段，用于下一还款场景试算
     */
    @ApiModelProperty("订单原始分期计划")
    private List<StagePlanInfoBo> originalStagePlanList;

    /**
     * 在计算过程中一致不变
     */
    @ApiModelProperty("订单原始分期计划")
    private List<StagePlanInfoBo> initOriginalStagePlanList;

    /**
     * 当期重算分期计划场景
     *
     * 2。 灵活还款
     * 3。 提前还当期按日计息
     */
    @ApiModelProperty(name = "是否重算分期计划")
    private boolean recalculateStagePlan;

    /**
     * 提前接结果
     */
    @ApiModelProperty("是否是提前结清")
    private EarlySettleTypeEnum earlySettleType;

    /**
     * 只表示行为不表示结果
     */
    @ApiModelProperty("是否提前结清sparking使用")
    private Boolean isEarlySettle;

    @ApiModelProperty("银行")
    private String bank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("产品代码")
    private String productCd;

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("结清配置")
    private SettleConfigs settleConfigs;

    @ApiModelProperty("计算版本")
    private CalculatorVersionEnum calculatorVersion;

    /**
     * 后续废弃，改用字段：repaySceneExtInfoMap
     * 原始资方回灌明细；
     * 根据配置判断确定需要回灌后，再赋值给bankRepayPlans，否则即使传递也不使用
     */
    @ApiModelProperty("原始资方回灌明细")
    private List<BankStagePlan> origBankRepayPlans;
    @ApiModelProperty("资方入账成分明细，传入成分还款金额")
    private List<BankStagePlan> bankRepayPlans;

    @ApiModelProperty("订单结息日期")
    private Date lastSettleDate;
    @ApiModelProperty("订单结息日期")
    private Date initLastSettleDate;

    @ApiModelProperty("还款后结息日期")
    private Date recalcSettleFeeDate;

    @ApiModelProperty("优惠券类型")
    private String couponType;

    @ApiModelProperty("上次结息后还利息")
    private Integer lastSettlePaidInt;

    @ApiModelProperty("上次结息后还担保费")
    private Integer lastSettlePaidGuarFee;

    @ApiModelProperty("存在子成分类型")
    private List<String> subComponentType;

    @ApiModelProperty("双保费切点")
    private BigDecimal warrantyPointcut;

    @ApiModelProperty("是否AMC放款")
    private boolean whetherAmc;

    @ApiModelProperty("AMC费用切线")
    private BigDecimal amcFeePointCut;

    @ApiModelProperty("灵活还款策略")
    @Deprecated
    private String freePayStartegyEnum;

    @ApiModelProperty("sparkling还款试算策略")
    private SparklingTrailStrategyEnum strategyEnum;

    /**
     * 仅表示入账阶段是否需要回灌
     */
    @ApiModelProperty("本次还款入账订单回灌类型")
    private RechargeTypeEnum rechargeTypeEnum;

    @ApiModelProperty("订单状态")
    private String loanStatus;

    @ApiModelProperty("优惠不追回：默认追回")
    private Boolean coupNoRecovery;

    @ApiModelProperty("协商还款状态")
    private String negotiateStatus;

    @ApiModelProperty("协商还款分期计划")
    private List<NegotiateRepaymentStagePlan> negotiateRepaymentStagePlanList;

    private RepayTxnModel.RepayPeriod repayPeriod;
    private RepayTxnModel.RepayCount repayCount;
    private RepayTxnModel.RepayResult repayResult;
    /**
     * 还款模式
     */
    private RepayTxnModel repayTxnModel;

    @ApiModelProperty("还款免息标识")
    public String repayFreeIntInd;
    @ApiModelProperty("优惠期限类型")
    private String repFreePeriodType;
    @ApiModelProperty("优惠期限期数")
    private Integer repFreePeriodValue;
    @ApiModelProperty("提前结清是否追回免息金额")
    private String retrieveAfterAdvSettle;
    @ApiModelProperty("入账方向")
    private String incomeDirection;

    public boolean isNegotiateOrder() {
        return "S".equals(negotiateStatus);
    }

    public List<StagePlanInfoBo> getRepayStagePlanList(){
        if(CollectionUtils.isEmpty(originalStagePlanList)) {
            return Lists.newArrayList();
        }
        List<StagePlanInfoBo> repayStagePlanList  = originalStagePlanList.stream()
                .filter(stagePlanBo -> repayStagePlanNos.contains(stagePlanBo.getStagePlanNo()))
                .sorted(Comparator.comparing(StagePlanInfoBo::getStageNo))
                .collect(Collectors.toList());

        repayStagePlanList.forEach(plan -> plan.setOrderNo(orderNo));
        return repayStagePlanList;
    }

    public void setRepayStagePlanList(List<StagePlanInfoBo> stagePlanList) {
        repayStagePlanNos = stagePlanList.stream()
                .map(StagePlanInfoBo::getStagePlanNo)
                .collect(Collectors.toList());
    }

}
