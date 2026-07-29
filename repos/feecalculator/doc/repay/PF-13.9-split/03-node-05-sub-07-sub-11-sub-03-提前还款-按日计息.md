# 提前还款-按日计息

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 15

## 流程图

```mermaid
flowchart TD
    N0(["开始"])
    N1{"原始金额赋值-提前还款"}
    N2{"剩余息费分配-记在下一期"}
    N3{"还款免息"}
    N4["免息处理"]
    N5{"剩余息费分配-不收取"}
    N6{"剩余息费计算-按日计息"}
    N7["应还金额计算-按定价按日计息"]
    N8["应还金额计算-按挡板按日计息"]
    N9["当期子成分计算"]
    N10["回灌处理"]
    N11["金额兜底处理-非回灌"]
    N12["金额兜底处理-回灌"]
    N13{"按日计息计算"}
    N14["还款前剩余本金已还清"]
    N0 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N1
    N0 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N3
    N3 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N4
    N3 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N1
    N6 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N5
    N6 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N2
    N7 --> N9
    N9 --> N6
    N8 --> N9
    N5 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N10
    N2 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N10
    N4 --> N6
    N2 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N11
    N5 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N11
    N10 --> N12
    N1 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N13
    N13 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N8
    N13 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N7
    N1 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N14
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 开始 | 原始金额赋值-提前还款 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd != "Y" or INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle != "N"` |
| 开始 | 还款免息 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd == "Y"  && INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle == "N"` |
| 还款免息 | 免息处理 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1` |
| 还款免息 | 原始金额赋值-提前还款 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1` |
| 剩余息费计算-按日计息 | 剩余息费分配-不收取 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.stageLeftFeeCalcRule == "NOT_FEE"` |
| 剩余息费计算-按日计息 | 剩余息费分配-记在下一期 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.stageLeftFeeCalcRule == "NEXT_STAGE"` |
| 剩余息费分配-不收取 | 回灌处理 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() != 0` |
| 剩余息费分配-记在下一期 | 回灌处理 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() != 0` |
| 剩余息费分配-记在下一期 | 金额兜底处理-非回灌 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() == 0` |
| 剩余息费分配-不收取 | 金额兜底处理-非回灌 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() == 0` |
| 原始金额赋值-提前还款 | 按日计息计算 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidPrincipal != 0` |
| 按日计息计算 | 应还金额计算-按挡板按日计息 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.earlyRepayRule == INNER.CONSTANTS.REPAY.earlyRepayRule.BY_HIGHEST_IRR` |
| 按日计息计算 | 应还金额计算-按定价按日计息 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.earlyRepayRule == INNER.CONSTANTS.REPAY.earlyRepayRule.BY_CUST_IRR` |
| 原始金额赋值-提前还款 | 还款前剩余本金已还清 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidPrincipal == 0` |

## 节点详情

### 开始

- 类型: `START`

### 原始金额赋值-提前还款

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 原始金额赋值-提前还款** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 原始金额赋值-提前还款 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo<br/>let leftPrin = plan.adjustAmountInfoBo.PRINCIPAL.postLeftValue` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin += ToInteger(leftPrin) ` |
| 提前结清首期应还金额初始化 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = 0` |
| 首期金额赋值 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo` | `// 剩余未还<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidPrincipal = <br/>plan.couponAmountInfoNewBo.PRINCIPAL.postLeftValue;<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee = <br/>plan.couponAmountInfoNewBo.FEE.postLeftValue;<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty = <br/>plan.couponAmountInfoNewBo.WARRANTY_FEE.postLeftValue;<br/>// 应还<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdPrin =<br/>plan.couponAmountInfoNewBo.PRINCIPAL.postValue;<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee = <br/>plan.couponAmountInfoNewBo.FEE.postValue;<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee = <br/>plan.couponAmountInfoNewBo.WARRANTY_FEE.postValue;` |

### 剩余息费分配-记在下一期

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 剩余息费** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 剩余息费 | `无条件` | `// 保费、利息调增；调增为负<br/><br/>// 剩余利息调整值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee = -INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt;<br/>// 剩余保费调整值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee = -(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee);` |

### 还款免息

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 免息处理

- 类型: `RULE`，执行模式: `ALL`

**规则集: 首期免息** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 首期免息 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = 0` |

### 剩余息费分配-不收取

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 剩余息费计算-不收取** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 剩余息费计算-不收取 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo+1` | `// 利息调增，保费调减，总金额不变;调增为负调减为正<br/><br/>// 剩余保费调整值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt,plan.componentAmountMap.WARRANTY_FEE.amount);<br/>// 剩余利息调整值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee = -INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee;` |

### 剩余息费计算-按日计息

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 剩余息费计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 剩余息费计算 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo` | `// 剩余计息天数<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = Max(getDiffDays(INPUT.REPAY.repayDate,plan.repaymentDate),0);<br/>// 剩余计息本金(总剩余本金 - 当期剩余本金)<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal -= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidPrincipal;<br/><br/>FlowLog.Append("【提前还当期后剩余计息天数"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay+"，对客定价："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate+"，保费切线："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate+"，计息本金："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal+"】");<br/><br/>// 剩余按日计息金额-对客定价<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay = calcRepayFeeByDays(<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay<br/>);<br/>// 剩余按日计息金额-资金成本<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay = calcRepayFeeByDays(<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay<br/>);<br/>// 四舍五入取整<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay,0);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay,0);` |

### 应还金额计算-按定价按日计息

- 类型: `RULE`，执行模式: `ALL`

**规则集: 应还金额计算-按定价按日计息** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算临时区域清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp = null` |
| 参数赋值 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee` |
| 当期还款金额计算 | `无条件` | `FlowLog.Append("【计息天数："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay+"，对客定价："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate+"，保费切线："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate+"，计息本金："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal+"】");<br/><br/>// 按日计息金额-对客定价<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay = calcRepayFeeByDays(<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay<br/>);<br/>// 按日计息金额-资金成本<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay = calcRepayFeeByDays(<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay<br/>);<br/>// 四舍五入取整<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay,0);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay,0);<br/><br/>//最终应还利息（和当期剩余取小）<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee = <br/>    Min(<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt,<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>    );<br/>// 最终应还保费 <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty =<br/>    Min(<br/>        Max(<br/>            INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt<br/>            - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt,<br/>            0),<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty<br/>    );` |

### 应还金额计算-按挡板按日计息

- 类型: `RULE`，执行模式: `ALL`

**规则集: 应还金额计算-按挡板按日计息** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算临时区域清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp = null` |
| 参数赋值 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.highestIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty` |
| 当期还款金额计算 | `无条件` | `FlowLog.Append("【计息天数："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay+"，对客定价："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate+"，保费切线："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate+"，计息本金："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal+"】");<br/><br/>// 按日计息金额-挡板费率计<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay = calcRepayFeeByDays(<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay<br/>);<br/>// 按日计息金额-资金成本<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay = calcRepayFeeByDays(<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay<br/>);<br/>// 四舍五入取整<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDay,0);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt = roundHalfUp(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDay,0);<br/><br/>// 最终应还利息（和当期应还取小）<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee = <br/>    Min(<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt,<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>    );<br/>// 最终应还保费（大于0且和当期应还取小）<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty =<br/>    Min(<br/>        Max(<br/>            INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.annAmtByDayInt<br/>            - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.capAmtByDayInt,<br/>            0),<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty<br/>    );<br/>` |

### 当期子成分计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 当期子成分计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 当期子成分计算 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Contains(CONSTANTS.REPAY.componentType.WARRANTY_FEE)` | `//计算24以内保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>roundHalfUp(<br/>	calcRepayFeeByDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].warrantyPointcut,<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay)<br/>,0);<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee,0);<br/>//兜底<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty, <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn);<br/><br/>//计算24以上保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn;<br/><br/>FlowLog.Append("【提前还当期场景计算子成分，保费1:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn+"；保费2:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut+"】")` |

### 回灌处理

- 类型: `RULE`，执行模式: `ALL`

**规则集: 回灌处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 回灌处理-回灌金额兜取小底 | `from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where ToInteger(bankPlan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and bankPlan.componentAmountMap.FEE.amount > INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty` | `FlowLog.Append("【回灌息费过大，兜底取小；资方回灌利息："+bankPlan.componentAmountMap.FEE.amount+"，取小后："+(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty)+"】");<br/>bankPlan.componentAmountMap.FEE.amount = Min(bankPlan.componentAmountMap.FEE.amount,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].<br/>processInfo.calTemp.output.adjustWarranty)` |
| 回灌处理-首期-有保费 | `from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where ToInteger(bankPlan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate != INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate` | `FlowLog.Append("【回灌前利息按日应收值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee+"，保费按日应收值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty+"】");<br/><br/>// 若利息调整，则保费做对应反向调整<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty = Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee - bankPlan.componentAmountMap.FEE.amount,0);<br/>// 再次和当期剩余保费取小<br/>// 为保证资方利息比数禾试算利息小时，回灌前后应还总金额不变，这里保费不再和当期取小 2024.05.13<br/>// INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty,INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty);<br/>// 回灌利息<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee = bankPlan.componentAmountMap.FEE.amount;<br/>FlowLog.Append("【回灌后利息按日应收值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee+"，保费按日应收值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty+"】");` |
| 回灌处理-首期-无保费 | `from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where ToInteger(bankPlan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate` | `FlowLog.Append("【回灌前利息按日应收值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee+"】");<br/>// 回灌利息<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee = bankPlan.componentAmountMap.FEE.amount;<br/>FlowLog.Append("【回灌后利息按日应收值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee+"】");` |
| 回灌处理-第二期-收取-有保费 | `from origOrder in INPUT.REPAY.orderList<br/>from plan in origOrder.originalStagePlanList<br/>from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where origOrder.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo and<br/>ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo + 1<br/>and ToInteger(bankPlan.stageNo) == ToInteger(plan.stageNo)<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate != INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.stageLeftFeeCalcRule == "NEXT_STAGE"` | `FlowLog.Append("【回灌前第二期利息调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");<br/>// 重算第二期调整值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee - (plan.adjustAmountInfoBo.FEE.postValue - bankPlan.componentAmountMap.FEE.amount);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee = plan.adjustAmountInfoBo.FEE.postValue - bankPlan.componentAmountMap.FEE.amount;<br/><br/>FlowLog.Append("【回灌后第二期利息调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");` |
| 回灌处理-第二期-不收取-有保费 | `from origOrder in INPUT.REPAY.orderList<br/>from plan in origOrder.originalStagePlanList<br/>from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where origOrder.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo and<br/>ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo + 1<br/>and ToInteger(bankPlan.stageNo) == ToInteger(plan.stageNo)<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate != INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.stageLeftFeeCalcRule == "NOT_FEE"` | `FlowLog.Append("【回灌前第二期利息调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");<br/>// 重算第二期调整值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee - (plan.adjustAmountInfoBo.FEE.postValue - bankPlan.componentAmountMap.FEE.amount),plan.componentAmountMap.WARRANTY_FEE.amount);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee = -INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee;<br/><br/>FlowLog.Append("【回灌后第二期利息调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");` |
| 回灌处理-第二期-无保费 | `from origOrder in INPUT.REPAY.orderList<br/>from plan in origOrder.originalStagePlanList<br/>from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where origOrder.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo and<br/>ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo + 1<br/>and ToInteger(bankPlan.stageNo) == ToInteger(plan.stageNo)<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate` | `FlowLog.Append("【回灌前第二期利息调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"】");<br/>// 重算第二期调整值<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee = plan.adjustAmountInfoBo.FEE.postValue - bankPlan.componentAmountMap.FEE.amount;<br/>FlowLog.Append("【回灌后第二期利息调减值："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"】");` |

### 金额兜底处理-非回灌

- 类型: `RULE`，执行模式: `ALL`

**规则集: 金额兜底处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 当期息费兜底处理 | `无条件` | `//调整金额赋值<br/>// 最终调整后金额 = 调前应还 - min(调前应还 - 调后应还，调前剩余应还)<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = <br/>    Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee <br/>    - Min(<br/>        (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee<br/>        - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee),<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>    ),0);<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = <br/>    Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee <br/>    + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty <br/>    - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee,0);<br/><br/>FlowLog.Append("【当期最终利息："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee+"，计算：Max("+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee+"- Min(("+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee+"- "+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee+"),"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee+"),0)】");` |
| 未来期息费兜底 | `// 息费记下下一期，且 当期息费调减值 < 第二期息费调增值 时增加兜底，防止提前还款后总金额变大<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty) > -(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee)<br/>&& <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.stageLeftFeeCalcRule == "NEXT_STAGE"` | `FlowLog.Append("【当期利息调减："+(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee)+"，保费调减："+(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty)+";未来期利息调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee = -Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty),-INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee = -Min((INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty -INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee),-INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee);<br/><br/>FlowLog.Append("【兜底重算，未来期利息调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");` |

### 金额兜底处理-回灌

- 类型: `RULE`，执行模式: `ALL`

**规则集: 决策节点1** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 当期息费兜底处理 | `无条件` | `//调整金额赋值<br/>// 最终调整后金额 = 调前应还 - min(调前应还 - 调后应还，调前剩余应还)<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee = <br/>    Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee <br/>    - Min(<br/>        (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee<br/>        - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee),<br/>        INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>    ),0);<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty = <br/>    Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee <br/>    + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty <br/>    - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee,0);<br/><br/>FlowLog.Append("【当期最终利息："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee+"，计算：Max("+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee+"- Min(("+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee+"- "+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee+"),"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee+"),0)】");` |
| 未来期息费兜底 | `// 息费记下下一期，且 当期息费调减值 < 第二期息费调增值 时增加兜底，防止提前还款后总金额变大<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty) > -(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee)<br/>&& <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.stageLeftFeeCalcRule == "NEXT_STAGE"` | `FlowLog.Append("【当期利息调减："+(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee)+"，保费调减："+(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty)+";未来期利息调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee = -Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty),-INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee = -Min((INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdFee + INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curSchdWarrantyFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty -INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee),-INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee);<br/><br/>FlowLog.Append("【兜底重算，未来期利息调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjFee+"，保费调整："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.nextAdjWarrantyFee+"】");` |

### 按日计息计算

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 按日计息计算1** (mode=ALL)

### 还款前剩余本金已还清

- 类型: `RULE`，执行模式: `ALL`

**规则集: 当期已本息保1结清1** (mode=ALL)
