# APR（提前结清） 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 4

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1[["公共参数（提前结清） 决策流"]]
    N2["计算调整值"]
    N3[["提前结清-调整值变动 决策流"]]
    N0 --> N1
    N1 --> N2
    N2 --> N3
```

## 节点详情

### 开始节点

- 类型: `START`

### 公共参数（提前结清） 决策流

> 子决策流（包含 5 个节点），详见对应文档。

### 计算调整值

- 类型: `RULE`，执行模式: `ALL`

**规则集: 原始金额计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 月利率计算 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.aprMonthFeeRate = <br/>Round(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.highestIrr / 12, 15)` |
| apr挡板应收金额 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.aprAmt = <br/>Round(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].principal * <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.aprMonthFeeRate *<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo)` |
| 原始已到期息费 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>and ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>let postFee = plan.adjustAmountInfoBo.FEE.postValue<br/>let postW = plan.adjustAmountInfoBo.WARRANTY_FEE.postValue  <br/>let postSum = ToInteger(postFee) + ToInteger(postW)` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW += ToInteger(postSum)` |
| 原始未还总息费 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let unPaidFee = plan.adjustAmountInfoBo.FEE.postLeftValue<br/>let unPaidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postLeftValue<br/>let leftSum = ToInteger(unPaidFee) + ToInteger(unPaidW)` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW += ToInteger(leftSum)` |
| 原始未还总息费1 | `//还款分期第一期提前结清单独统计剩余未还息费--可能因为优惠券优惠了还款第一期<br/>from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseRepayPlanList<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>let unPaidFee = plan.baseAdjustAmountInfoBo.FEE.postLeftValue<br/>let unPaidW = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.postLeftValue<br/>let leftSum = ToInteger(unPaidFee) + ToInteger(unPaidW)` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW += ToInteger(leftSum)` |
| 原始剩余未还总本金 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let leftPrin = plan.adjustAmountInfoBo.PRINCIPAL.postValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin += ToInteger(leftPrin) ` |
| 提前结清首期应还金额初始化 | `无条件` | `//提前结清当期未还利息<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = 0<br/>//提前结清当期未还担保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = 0<br/>//提前结清当期未还提前结清手续费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidEarlySettleFee = 0` |
| 提前结清首期应还金额 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseRepayPlanList<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo` | `//提前结清当期未还利息<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = <br/>plan.baseAdjustAmountInfoBo.FEE.postLeftValue<br/>//提前结清当期未还担保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = <br/>plan.baseAdjustAmountInfoBo.WARRANTY_FEE.postLeftValue<br/>//提前结清当期未还提前结清手续费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidEarlySettleFee = <br/>plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.postLeftValue` |

**规则集: 调整金额计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算临时区域清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp = null` |
| 调整金额计算入参 | `无条件` | `//注意使用天数：useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.highestIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankEarlySettleFlag<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankFee` |
| 调整金额计算 | `无条件` | `calEarlySettleAdjustAmt(<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee<br/>)` |
| 调整金额赋值 | `无条件` | `//调整金额赋值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty` |
| 提前结清总应收 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt = <br/>Max(<br/>Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.aprAmt -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW,<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW),<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt<br/>)` |
| 提前结清手续费 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt =<br/>Max(0, (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee<br/>))` |
| 提前结清手续费1 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidEarlySettleFee > 0` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt = 0` |

### 提前结清-调整值变动 决策流

> 子决策流（包含 2 个节点），详见对应文档。
