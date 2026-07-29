# 优惠券-提前结清 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 5

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["初始化"]
    N2["子保费优惠值计算"]
    N3["IRR挡板"]
    N4["IRR按日计息"]
    N0 --> N1
    N1 --> N2
    N2 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N3
    N2 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N4
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 子保费优惠值计算 | IRR挡板 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType ==  CONSTANTS.REPAY.earlySettleFeeRule.EARLY_SETTLE_BY_HIGHEST_IRR` |
| 子保费优惠值计算 | IRR按日计息 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType ==  CONSTANTS.REPAY.earlySettleFeeRule.EARLY_SETTLE_BY_DAY` |

## 节点详情

### 开始节点

- 类型: `START`

### 初始化

- 类型: `RULE`，执行模式: `ALL`

**规则集: 初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算临时区域清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp = null` |
| 优惠列表初始化 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseRepayPlanList` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponPlanList.Append(couponPlanList with {<br/>	stagePlanNo = plan.stagePlanNo,<br/>	stageNo = plan.stageNo,<br/>	FEE = FEE with {<br/>		couponValue = 0<br/>	},<br/>	WARRANTY_FEE = WARRANTY_FEE with {<br/>		couponValue = 0<br/>	},<br/>	WARRANTY_FEE_IN = WARRANTY_FEE_IN with {<br/>		couponValue = 0<br/>	},<br/>	WARRANTY_FEE_OUT = WARRANTY_FEE_OUT with {<br/>		couponValue = 0<br/>	},<br/>	EARLY_SETTLE_FEE = EARLY_SETTLE_FEE with {<br/>		couponValue = 0<br/>	}<br/>})` |
| 调整金额计算入参 | `无条件` | `//注意使用天数：freeDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.highestIrr<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standUnpaidTotPrin<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freeDay<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidFee<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curUnpaidWarranty<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankEarlySettleFlag<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankFee` |
| 调整金额计算 | `无条件` | `calEarlySettleAdjustAmt(<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.annFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.capFeeRate,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.highestIrr,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.standPrincipal,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curFee,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.curWarranty,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankEarlySettleFlag,<br/>	INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.bankFee<br/>)` |

### 子保费优惠值计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 子保费优惠值计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 子保费优惠值计算 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Contains(CONSTANTS.REPAY.componentType.WARRANTY_FEE)` | `//计算24以内保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>roundHalfUp(<br/>	calcRepayFeeByDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.principal,<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].warrantyPointcut,<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.input.calDay)<br/>,0);<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>Max(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee,0)<br/>//兜底<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn = <br/>Min(<br/>	Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty, <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty), <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn)<br/><br/>//计算24以上保费<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut = <br/>Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty, <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty) -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn` |

### IRR挡板

- 类型: `RULE`，执行模式: `ALL`

**规则集: 调整金额计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 提前结清总应收金额计算 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponPlanList[0].couponTotAmt = <br/>Min(<br/>(<br/>    (INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.standPaidTotFeeAndW + <br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.irrAmtByDayInt) <br/>    -<br/>    INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origPaidTotFeeAndW<br/>),<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotFeeAndW<br/>)<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponPlanList[0].couponTotAmt = <br/>Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponPlanList[0].couponTotAmt, INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleTotAmt)` |
| 调整金额赋值 | `无条件` | `from coup in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponPlanList<br/>where coup.stageNo == 1<br/>update {<br/>	coup.FEE.couponValue = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee, INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee)<br/>	coup.WARRANTY_FEE.couponValue = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty, INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty)<br/>	coup.WARRANTY_FEE_IN.couponValue = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn<br/>	coup.WARRANTY_FEE_OUT.couponValue = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut<br/>	coup.EARLY_SETTLE_FEE.couponValue =<br/>		Max(0, coup.couponTotAmt - <br/>		coup.FEE.couponValue -<br/>		coup.WARRANTY_FEE.couponValue)<br/><br/>}` |

### IRR按日计息

- 类型: `RULE`，执行模式: `ALL`

**规则集: 调整金额计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 调整金额赋值 | `无条件` | `from coup in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponPlanList<br/>where coup.stageNo == 1<br/>update {<br/>	coup.FEE.couponValue = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustFee, INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleFee)<br/>	coup.WARRANTY_FEE.couponValue = Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.calTemp.output.adjustWarranty, INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarranty)<br/>	coup.WARRANTY_FEE_IN.couponValue = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyIn<br/>	coup.WARRANTY_FEE_OUT.couponValue = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlySettleWarrantyOut<br/>}` |
