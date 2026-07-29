# IRR挡板（提前结清） 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 13

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1[["公共参数（提前结清） 决策流"]]
    N2{"等额本息入参初始化"}
    N3[["借款分期计划计算-分期制本息计算 决策流"]]
    N4["挡板分期计划备份"]
    N5{"原始金额计算"}
    N6["调整金额计算"]
    N7[/"空行动项"\]
    N8["子成分计算逻辑"]
    N9[["提前结清-调整值变动 决策流"]]
    N10{"原始金额计算-还款免息逻辑"}
    N11["调整金额计算-首期免息"]
    N12[["等额本息 决策流"]]
    N0 --> N1
    N1 --> N2
    N2 -->|"INPUT.REPAY.isBill "| N3
    N2 -->|"!INPUT.REPAY.isBill"| N12
    N3 --> N4
    N4 --> N5
    N5 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N6
    N5 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N10
    N6 --> N7
    N7 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N8
    N7 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N9
    N8 --> N9
    N10 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N6
    N10 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N11
    N11 --> N7
    N12 --> N4
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 等额本息入参初始化 | 借款分期计划计算-分期制本息计算 决策流 | `INPUT.REPAY.isBill ` |
| 等额本息入参初始化 | 等额本息 决策流 | `!INPUT.REPAY.isBill` |
| 原始金额计算 | 调整金额计算 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd != "Y" or INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle != "N"` |
| 原始金额计算 | 原始金额计算-还款免息逻辑 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd == "Y"  && INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle == "N"` |
| 空行动项 | 子成分计算逻辑 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Contains(CONSTANTS.REPAY.componentType.WARRANTY_FEE)` |
| 空行动项 | 提前结清-调整值变动 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Count() == 0` |
| 原始金额计算-还款免息逻辑 | 调整金额计算 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1` |
| 原始金额计算-还款免息逻辑 | 调整金额计算-首期免息 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1` |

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
| 等额本息入参初始化 | `无条件` | `//入参初始化<br/>INNER.LEND_TRIAL.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].principal<br/>INNER.LEND_TRIAL.totalStage = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].totalStage<br/>INNER.LEND_TRIAL.annualFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.highestIrr<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.highestIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList.Clear()` |
| 等额本息入参初始化 | `from order in INPUT.REPAY.orderList<br/>from plan in order.originalStagePlanList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>and plan.stageNo=="1"` | `//第一期的还款日期<br/>INNER.LEND_TRIAL.firstBillRepayDay = plan.repaymentDate<br/>//起息日<br/>INNER.LEND_TRIAL.lendDate = order.firstInterestDate<br/><br/>INNER.LEND_TRIAL.TEMP.tempDate = plan.repaymentDate` |

### 借款分期计划计算-分期制本息计算 决策流

> 子决策流（包含 8 个节点），详见对应文档。

### 挡板分期计划备份

- 类型: `RULE`，执行模式: `ALL`

**规则集: 挡板分期计划备份** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 挡板分期计划备份 | `from plan in OUTPUT.LEND.trialPlans` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList.Append(standardPlanList with {<br/>    principal = plan.principal,<br/>    fee = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    repayDay = plan.repaymentDate,<br/>    stage = plan.stageNo<br/>})<br/>` |

### 原始金额计算

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 计算原始金额** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 原始已还息费-历史期 | `from order in INPUT.REPAY.orderList<br/>from plan in order.originalStagePlanList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>and <br/>ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let paidFee = plan.adjustAmountInfoBo.FEE.postValue<br/>let paidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postValue  ` | `// 历史期以`应还金额`作为还款金额<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW += (ToInteger(paidFee) + ToInteger(paidW)) <br/>` |
| 原始已还息费-当期及未来期 | `from order in INPUT.REPAY.orderList<br/>from plan in order.originalStagePlanList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>and <br/>ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>and (plan.adjustAmountInfoBo.FEE.postValue != plan.adjustAmountInfoBo.FEE.postLeftValue or plan.adjustAmountInfoBo.WARRANTY_FEE.postValue != plan.adjustAmountInfoBo.WARRANTY_FEE.postLeftValue)<br/>let paidFee = plan.adjustAmountInfoBo.FEE.postValue - plan.adjustAmountInfoBo.FEE.postLeftValue<br/>let paidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postValue - plan.adjustAmountInfoBo.WARRANTY_FEE.postLeftValue  ` | `// 当期以`应还金额 - 剩余未还`作为还款金额<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW += (ToInteger(paidFee) + ToInteger(paidW));<br/><br/>FlowLog.Append(plan.stagePlanNo + "当期已还金额处理，已还利息："+paidFee+"保费："+paidW);<br/>` |
| 原始未还总息费 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>//防止跳期或提前还多期再结清情况<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>and ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>let unPaidFee = plan.adjustAmountInfoBo.FEE.postLeftValue<br/>let unPaidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postLeftValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW += (ToInteger(unPaidFee) + ToInteger(unPaidW)) ` |
| 原始未还总息费1 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>let unPaidFee = plan.couponAmountInfoNewBo.FEE.postLeftValue<br/>let unPaidW = plan.couponAmountInfoNewBo.WARRANTY_FEE.postLeftValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW += (ToInteger(unPaidFee) + ToInteger(unPaidW)) ` |
| 原始未还总本金 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let leftPrin = plan.adjustAmountInfoBo.PRINCIPAL.postValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin += ToInteger(leftPrin)` |
| 挡板剩余未还总本金 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList<br/>where plan.stage >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let leftPrin = plan.principal` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standUnpaidTotPrin += ToInteger(leftPrin)<br/>` |
| 挡板已还息费 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList<br/>where plan.stage < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let paidFee = plan.fee<br/>let paidW = plan.warrantyFee<br/>let paidSum = ToInteger(paidFee) + ToInteger(paidW)` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standPaidTotFeeAndW += ToInteger(paidSum)` |
| 提前结清首期应还金额初始化 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = 0` |
| 提前结清首期应还金额 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and <br/>//当前提前结清逻辑<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = <br/>plan.couponAmountInfoNewBo.FEE.postLeftValue<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = <br/>plan.couponAmountInfoNewBo.WARRANTY_FEE.postLeftValue<br/>//提前结清首期子保费未还金额<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarrantyIn = <br/>plan.subCouponAmountInfoNewBo.WARRANTY_FEE_IN.postLeftValue<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarrantyOut = <br/>plan.subCouponAmountInfoNewBo.WARRANTY_FEE_OUT.postLeftValue` |

### 调整金额计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 调整金额计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算临时区域清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp = null` |
| 调整金额计算入参 | `无条件` | `//注意使用天数：useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.highestIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankEarlySettleFlag<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankFee` |
| 调整金额计算 | `无条件` | `calEarlySettleAdjustAmt(<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee<br/>)` |
| 调整金额赋值 | `无条件` | `//调整金额赋值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee;<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty;<br/>FlowLog.Append("【当期应收利息："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee+"，当期应收保费："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty+",挡板计息天数："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay+"，应还计息天数："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay+"】");` |
| 剩余息费计算 | `// 灰度内，未来期提前结清，结息日期不为空且小于还款日<br/>from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate.Year != 1<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay != INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayCount == "SETTLE"` | `FlowLog.Append("【提前结清，以结息日期重算；结息日期："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate+"还款日："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayDate+"】");<br/>// 计息日期 【还款日 - 结息时间】<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay;<br/>// 按日计息-按定价<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay = calcRepayFeeByDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay);<br/>// 按日计息-按保费切线<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay = calcRepayFeeByDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay);<br/>// 四舍五入<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay,0);<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay,0);<br/>//最终调整利息<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt, plan.couponAmountInfoNewBo.FEE.postValue);<br/>//最终调整保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt, plan.couponAmountInfoNewBo.WARRANTY_FEE.postValue);<br/>FlowLog.Append("【还未来期，以结息日期重算;重算后当期应收利息："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee+"，当期应收保费："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty+",计息天数："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay+"】");` |
| 提前结清总应收 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt = <br/>Min(<br/>(<br/>    (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standPaidTotFeeAndW + <br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.irrAmtByDayInt) <br/>    -<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW<br/>),<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW<br/>)` |
| 提前结清手续费 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt =<br/>Max(0,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty)` |

### 空行动项

- 类型: `SCRIPT`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 子成分计算逻辑

- 类型: `RULE`，执行模式: `ALL`

**规则集: 子保费计算逻辑** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 子保费1金额计算 | `无条件` | `//计算24以内保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>roundHalfUp(<br/>	calcRepayFeeByDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].warrantyPointcut,<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay)<br/>,0);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee,0)<br/>//兜底<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty, <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn)` |
| 子保费1金额计算-兜底 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn > INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarrantyIn` | `//保1兜底<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarrantyIn` |
| 子保费2金额计算-默认 | `无条件` | `//计算24以上保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn` |
| 子保费2金额计算-兜底 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut  > INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarrantyOut` | `FlowLog.Append("触发提前结清保费2兜底及保费重算，兜底前： 保2:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut+"，总保费:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty+"，提前结清手续费："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt);<br/><br/>// 保2兜底<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarrantyOut;<br/><br/>// 重算保费及提前结清手续费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut;<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt =<br/>Max(0,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty);<br/><br/>FlowLog.Append("触发提前结清保费2兜底及保费重算，兜底后： 保2:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut+"，总保费:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty+"，提前结清手续费："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt);` |

### 提前结清-调整值变动 决策流

> 子决策流（包含 2 个节点），详见对应文档。

### 原始金额计算-还款免息逻辑

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 还款免息逻辑** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 已还金额初始化 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standPaidTotFeeAndW = 0` |
| 原始已还息费 | `from order in INPUT.REPAY.orderList<br/>from plan in order.originalStagePlanList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>//首期免息逻辑，不统计第一期息费<br/>and ToInteger(plan.stageNo) > 1 <br/>and ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let paidFee = plan.adjustAmountInfoBo.FEE.postValue<br/>let paidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postValue  ` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW += (ToInteger(paidFee) + ToInteger(paidW)) <br/>` |
| 挡板已还息费 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standardPlanList<br/>where <br/>//首期免息逻辑，不统计第一期息费<br/>plan.stage > 1<br/>and plan.stage < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let paidFee = plan.fee<br/>let paidW = plan.warrantyFee<br/>let paidSum = ToInteger(paidFee) + ToInteger(paidW)` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standPaidTotFeeAndW += ToInteger(paidSum)` |

### 调整金额计算-首期免息

- 类型: `RULE`，执行模式: `ALL`

**规则集: 调整金额计算-首期免息** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 调整金额计算-首期免息 | `无条件` | `//调整金额赋值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleAmt = 0` |

### 等额本息 决策流

> 子决策流（包含 8 个节点），详见对应文档。
