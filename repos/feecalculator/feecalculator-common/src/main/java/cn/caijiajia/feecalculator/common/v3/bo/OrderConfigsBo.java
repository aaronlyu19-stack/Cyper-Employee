package cn.caijiajia.feecalculator.common.v3.bo;

import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.bo.config.PrincipalEarlySettleConfig;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-26 16:25
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderConfigsBo {

    /**
     * 提前结清 or 提前还当期
     */
    @ApiModelProperty("结清计算规则")
    private EarlySettleFeeRuleEnum earlySettleFeeRule;

    @ApiModelProperty("资金方收费上限")
    private BigDecimal highestIrr;

    @ApiModelProperty("是否有保费")
    private boolean containWarranty;

    @ApiModelProperty("资金成本")
    private BigDecimal capitalIrr;

    /**
     * 资金配置中心基础配置
     */
    @ApiModelProperty("资方回灌类型")
    private RechargeTypeEnum rechargeType;

    @ApiModelProperty("还款模式")
    private RepayTxnModel repayTxnModel;

    /**
     * 账务车间配置，后续改成代码自动映射；
     * - `资方扣资方应收`:默认本息结清按提前结清处理
     * - `资方扣本息保1`:默认本息保1结清按提前结清处理
     */
    @ApiModelProperty("提前结清判断规则")
    private EarlySettleJudgeTypeEnum earlySettleJudgeTypeEnum;

    /**
     * 全部还款标识，提前结清入账时使用
     * 当前判断逻辑：
     * 提前结清场景下，存在`资方扣资方应收`类扣款单，则记录为true（后续可能交由repayengine传递）
     *
     * 背景：客账资账成分解耦后，由于试算尾差问题，两边提前结清本息金额可能会存在差异
     * 若：数禾试算本息 > 资方试算本息
     * 且：资方扣成功我方扣失败
     * 业务诉求：此时资账已结清，故客账需要按提前结清固定金额并入账；
     * 问题：扣款金额不能覆盖数禾本息，若继续使用当前配置：earlySettleJudgeTypeEnum中`本息结清按提前结清处理`，客账会将此次还款判断为部分还款，按提前还多期全收入账
     *
     * 后续全量场景改造后，earlySettleJudgeTypeEnum配置可废弃
     *
     */
    @ApiModelProperty("全部还款标识")
    private boolean isSettle;

    @ApiModelProperty("还款优惠券可抵扣的余额成分 null or empty 所有都允许(默认)")
    private List<ComponentsEnum> allowCouponComponents;

    @ApiModelProperty("资方提前结清收取金额明细")
    private BankEarlySettleInfo bankEarlySettleInfo;

    @ApiModelProperty("冲账顺序")
    private List<OrderedItem<ComponentsEnum>> incomeOrder;

    @ApiModelProperty("本金法提前结清费率配置")
    private PrincipalEarlySettleConfig principalEarlySettleConfig;

    @ApiModelProperty("免息日配置")
    private AmountItemChangeBo amountItemChangeBo;

    @ApiModelProperty("优惠券生效类型")
    private String couponEffectiveType;

    /**
     * 只有海尔消金使用
     */
    @ApiModelProperty("资方回灌计划")
    @Deprecated
    private List<BankStagePlan> bankRepayPlans;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.EarlyRepayRuleEnum
     */
    @ApiModelProperty(name = "提前还当期收费方式")
    private String earlyRepayRule;

    /**
     * NEXT_STAGE:记在下一期
     * NOT_FEE:不收取
     */
    @ApiModelProperty(name = "当期剩余息费收取方式")
    private String stageLeftFeeCalcRule;

    /**
     * 挡板费率。格式：0.24
     */
    @ApiModelProperty(name = "提前还当期挡板")
    private BigDecimal earlyRepayLimitRate;


    @ApiModelProperty(name = "依赖资方试算场景")
    private String[] fundTrialScenes;

    @ApiModelProperty(name = "回灌资方入账场景")
    private String[] fundIncomeRechargeScenes;

    @ApiModelProperty(name = "灵活还款算法")
    private RepayAlgorithmEnum algorithmType;
}
