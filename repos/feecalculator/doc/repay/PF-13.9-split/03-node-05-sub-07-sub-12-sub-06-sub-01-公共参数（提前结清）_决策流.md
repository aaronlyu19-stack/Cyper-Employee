# 公共参数（提前结清） 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 5

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["基础参数"]
    N2["计算使用天数"]
    N3["计算免息天数"]
    N4["资方试算初始化"]
    N0 --> N1
    N1 --> N2
    N1 --> N3
    N1 --> N4
```

## 节点详情

### 开始节点

- 类型: `START`

### 基础参数

- 类型: `RULE`，执行模式: `ALL`

**规则集: 费率初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 费率初始化 | `无条件` | `//对客利率-券后利率<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].annualFeeRate<br/>//风险利率-原始利率<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.riskFeeRate = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].riskFeeRate<br/>//挡板利率<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.highestIrr = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.highestIrr<br/>//对资利率<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.capitalIrr<br/>//默认提前结清的计息日<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlyRepayDate =  <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].firstInterestDate<br/>` |

**规则集: 获取提前结清分期** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 获取分期提前结清分期数 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo = <br/>from plan in order.originalStagePlanList<br/>where plan.repaymentDate >= INPUT.REPAY.repayDate<br/>compute Min(ToInteger(plan.stageNo))<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo = <br/>from plan in order.originalStagePlanList<br/>where order.repayStagePlanNos.Contains(plan.stagePlanNo)<br/>compute Min(ToInteger(plan.stageNo))` |
| 获取提前结清分期信息 | `from order in INPUT.REPAY.orderList<br/>where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo<br/>from plan in order.originalStagePlanList<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo-1` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlyRepayDate = plan.repaymentDate<br/>` |

### 计算使用天数

- 类型: `RULE`，执行模式: `ALL`

**规则集: 计算使用天数** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 首期计算 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay = <br/>getDiffDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].firstInterestDate,INPUT.REPAY.repayDate)+1;` |
| 非首期计算 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay = <br/>getDiffDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.earlyRepayDate,INPUT.REPAY.repayDate)<br/><br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay = <br/>getDiffDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate, INPUT.REPAY.repayDate);` |
| 计息天数（以结息日期重算） | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate.Year != 1` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay = <br/>Max(0,getDiffDays(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate, INPUT.REPAY.repayDate));` |
| 校验 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate.Year != 1 <br/>and<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay != INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay` | `FlowLog.Append("【订单："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo+",挡板计息天数"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay+"不等于实际计息天数"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay+","+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType+",bank:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].bank+"】");<br/><br/>OUTPUT.REPAY.errLog.Append("【订单："+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo+",挡板计息天数"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay+"不等于实际计息天数"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay+","+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType+",bank:"+INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].bank+"】");` |

### 计算免息天数

- 类型: `RULE`，执行模式: `ALL`

**规则集: 计算免息天数** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算免息天数 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.amountItemChangeBo.val > 0<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.amountItemChangeBo.componentsEnumList.Count() > 0<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freeDay = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.amountItemChangeBo.val` |

### 资方试算初始化

- 类型: `RULE`，执行模式: `ALL`

**规则集: 资方试算初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 资方试算提前结清标示初始化 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankEarlySettleFlag = false` |
| 资方试算初始化 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.bankEarlySettleInfo.bankEarlySettle` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankFee = <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.bankEarlySettleInfo.bankAdjustedComponents.FEE<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankEarlySettleFlag = true` |
