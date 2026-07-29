# 客户定价挡板（提前结清） 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 8

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1[["公共参数（提前结清） 决策流"]]
    N2{"等额本息入参初始化"}
    N3[["借款分期计划计算-分期制本息计算 决策流"]]
    N4["挡板分期计划备份"]
    N5["调整金额计算"]
    N6[["提前结清-调整值变动 决策流"]]
    N7[["等额本息 决策流"]]
    N0 --> N1
    N1 --> N2
    N2 -->|"INPUT.REPAY.isBill "| N3
    N2 -->|"!INPUT.REPAY.isBill"| N7
    N3 --> N4
    N4 --> N5
    N5 --> N6
    N7 --> N4
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 等额本息入参初始化 | 借款分期计划计算-分期制本息计算 决策流 | `INPUT.REPAY.isBill ` |
| 等额本息入参初始化 | 等额本息 决策流 | `!INPUT.REPAY.isBill` |

## 节点详情

### 开始节点

- 类型: `START`

### 公共参数（提前结清） 决策流

> 子决策流（包含 5 个节点），详见对应文档。

### 等额本息入参初始化

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 等额本息入参初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 等额本息入参初始化 | `无条件` | `//入参初始化<br/>INNER.LEND_TRIAL.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].principal<br/>INNER.LEND_TRIAL.totalStage = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].totalStage<br/>INNER.LEND_TRIAL.annualFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].riskFeeRate<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].riskFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList.Clear()` |
| 等额本息入参初始化 | `from order in INPUT.REPAY.orderList<br/>from plan in order.originalStagePlanList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>and plan.stageNo=="1"` | `//第一期的还款日期<br/>INNER.LEND_TRIAL.firstBillRepayDay = plan.repaymentDate<br/>//起息日<br/>INNER.LEND_TRIAL.lendDate = order.firstInterestDate<br/><br/>INNER.LEND_TRIAL.TEMP.tempDate = plan.repaymentDate` |

### 借款分期计划计算-分期制本息计算 决策流

> 子决策流（包含 8 个节点），详见对应文档。

### 挡板分期计划备份

- 类型: `RULE`，执行模式: `ALL`

**规则集: 挡板分期计划备份** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 挡板分期计划备份 | `from plan in OUTPUT.LEND.trialPlans` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList.Append(standardPlanList with {<br/>    principal = plan.principal,<br/>    fee = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    repayDay = plan.repaymentDate,<br/>    stage = plan.stageNo<br/>})<br/>` |

### 调整金额计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 计算原始金额** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 原始已还息费 | `from order in INPUT.REPAY.orderList<br/>from plan in order.originalStagePlanList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>and <br/>ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let paidFee = plan.adjustAmountInfoBo.FEE.postValue<br/>let paidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postValue  ` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW += (ToInteger(paidFee) + ToInteger(paidW)) <br/>` |
| 原始未还总息费 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>//防止跳期或提前还多期再结清情况<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>and ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>let unPaidFee = plan.adjustAmountInfoBo.FEE.postLeftValue<br/>let unPaidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postLeftValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW += (ToInteger(unPaidFee) + ToInteger(unPaidW)) ` |
| 原始未还总息费1 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>let unPaidFee = plan.couponAmountInfoNewBo.FEE.postLeftValue<br/>let unPaidW = plan.couponAmountInfoNewBo.WARRANTY_FEE.postLeftValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW += (ToInteger(unPaidFee) + ToInteger(unPaidW)) ` |
| 原始未还总本金 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let leftPrin = plan.adjustAmountInfoBo.PRINCIPAL.postValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin += ToInteger(leftPrin)` |
| 挡板剩余未还总本金 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList<br/>where plan.stage >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let leftPrin = plan.principal` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standUnpaidTotPrin += ToInteger(leftPrin)<br/>` |
| 挡板已还息费 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList<br/>where plan.stage < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let paidFee = plan.fee<br/>let paidW = plan.warrantyFee<br/>let paidSum = ToInteger(paidFee) + ToInteger(paidW)` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standPaidTotFeeAndW += ToInteger(paidSum)` |
| 提前结清首期应还金额初始化 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = 0` |
| 提前结清首期应还金额 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and <br/>//当前提前结清逻辑<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = <br/>plan.couponAmountInfoNewBo.FEE.postLeftValue<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = <br/>plan.couponAmountInfoNewBo.WARRANTY_FEE.postLeftValue` |

**规则集: 调整金额计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算临时区域清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp = null` |
| 调整金额计算入参 | `无条件` | `//注意使用天数：useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.riskFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankEarlySettleFlag<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankFee` |
| 调整金额计算 | `无条件` | `calEarlySettleAdjustAmt(<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee<br/>)` |
| 调整金额赋值 | `无条件` | `//调整金额赋值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty` |
| 提前结清总应收 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt = <br/>Min(<br/>(<br/>    (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standPaidTotFeeAndW + <br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.irrAmtByDayInt) <br/>    -<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW<br/>),<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW<br/>)` |
| 提前结清手续费 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt =<br/>Max(0,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty)` |

### 提前结清-调整值变动 决策流

> 子决策流（包含 2 个节点），详见对应文档。

### 等额本息 决策流

> 子决策流（包含 8 个节点），详见对应文档。
