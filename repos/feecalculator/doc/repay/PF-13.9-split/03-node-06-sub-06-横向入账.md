# 横向入账

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 9

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1{"扣款单分期初始化"}
    N2[["常规-入账分配"]]
    N3[/"分期索引递增"\]
    N4[["回灌-入账分配"]]
    N5[["灵活还款-入账分配"]]
    N6["分期索引初始化"]
    N7{"常规-入账分配"}
    N8[["提前还当期-入账分配"]]
    N1 -->|"INNER.REPAY_DEDUCT.strategyEnum == CONSTANTS.REPAY..."| N4
    N1 -->|"INNER.REPAY_DEDUCT.freePayStrategyEnums.Contains(I..."| N5
    N2 --> N3
    N3 -->|"INNER.REPAY_DEDUCT.stageIndex < INNER.REPAY_DEDUCT..."| N1
    N4 --> N3
    N5 --> N3
    N0 --> N6
    N6 --> N1
    N1 -->|"INNER.REPAY_DEDUCT.strategyEnum == CONSTANTS.REPAY..."| N7
    N7 -->|"INNER.REPAY_DEDUCT.repayTxnModel != 'EARLY_SINGLE_..."| N2
    N7 -->|"INNER.REPAY_DEDUCT.repayTxnModel == 'EARLY_SINGLE_..."| N8
    N8 --> N3
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 扣款单分期初始化 | 回灌-入账分配 | `INNER.REPAY_DEDUCT.strategyEnum == CONSTANTS.REPAY.trailStrategyEnum.ALL_RECHARGE` |
| 扣款单分期初始化 | 灵活还款-入账分配 | `INNER.REPAY_DEDUCT.freePayStrategyEnums.Contains(INNER.REPAY_DEDUCT.strategyEnum)` |
| 分期索引递增 | 扣款单分期初始化 | `INNER.REPAY_DEDUCT.stageIndex < INNER.REPAY_DEDUCT.stageCount //and INNER.REPAY_DEDUCT.deductInfo[INNER.REPAY_DEDUCT.deductIndex].repaymentAmt > 0` |
| 扣款单分期初始化 | 常规-入账分配 | `INNER.REPAY_DEDUCT.strategyEnum == CONSTANTS.REPAY.trailStrategyEnum.SH_NORMAL \|\| INNER.REPAY_DEDUCT.strategyEnum == CONSTANTS.REPAY.trailStrategyEnum.PF_RECHARGE_NORMAL` |
| 常规-入账分配 | 常规-入账分配 | `INNER.REPAY_DEDUCT.repayTxnModel != "EARLY_SINGLE_FULL"` |
| 常规-入账分配 | 提前还当期-入账分配 | `INNER.REPAY_DEDUCT.repayTxnModel == "EARLY_SINGLE_FULL"` |

## 节点详情

### 开始节点

- 类型: `START`

### 扣款单分期初始化

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 入账策略初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 扣款单分期初始化 | `from plan in INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].incomeRepayPlanList<br/>where plan.stagePlanNo == INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].incomeRepayPlanList[INNER.REPAY_DEDUCT.stageIndex].stagePlanNo<br/>from order in INNER.REPAY_EARLYSETTLE.orderInfo<br/>where order.orderNo == INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].orderNo` | `INNER.REPAY_DEDUCT.deductInfo[INNER.REPAY_DEDUCT.deductIndex].deducteRepayPlanList.Append(deducteRepayPlanList with {<br/>    orderNo = plan.orderNo,<br/>    stagePlanNo = plan.stagePlanNo,<br/>    stageNo = plan.stageNo,<br/>    stmtNo = plan.stmtNo,<br/>    repaymentDate = plan.repaymentDate,<br/>    repayTxnModel = order.repayTxnModel,<br/>    strategyEnum = order.strategyEnum<br/>})` |
| 入账策略获取 | `from deduct in INNER.REPAY_DEDUCT.deductInfo[INNER.REPAY_DEDUCT.deductIndex].deducteRepayPlanList<br/>where deduct.orderNo == INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].orderNo` | `INNER.REPAY_DEDUCT.strategyEnum = deduct.strategyEnum;<br/>INNER.REPAY_DEDUCT.repayTxnModel = deduct.repayTxnModel;` |

### 常规-入账分配

> 子决策流（包含 23 个节点），详见对应文档。

### 分期索引递增

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 回灌-入账分配

> 子决策流（包含 21 个节点），详见对应文档。

### 灵活还款-入账分配

> 子决策流（包含 21 个节点），详见对应文档。

### 分期索引初始化

- 类型: `RULE`，执行模式: `ALL`

**规则集: 决策节点1** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 分期索引清空 | `无条件` | `INNER.REPAY_DEDUCT.stageIndex = 0<br/>INNER.REPAY_DEDUCT.stageCount = 0` |
| 分期索引初始化 | `无条件` | `INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].stageIndex = 0<br/>INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].stageCount = INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].incomeRepayPlanList.Count()` |
| 分期索引初始化 | `无条件` | `INNER.REPAY_DEDUCT.stageIndex = 0<br/>INNER.REPAY_DEDUCT.stageCount = INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].incomeRepayPlanList.Count()` |

### 常规-入账分配

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 常规-入账分配1** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 日志记录 | `无条件` | `FlowLog.Append("【分期："+INNER.REPAY_DEDUCT.incomeRepayOrderList[INNER.REPAY_DEDUCT.orderIndex].incomeRepayPlanList[INNER.REPAY_DEDUCT.stageIndex].stagePlanNo+"执行入账分配，repayTxnModel："+INNER.REPAY_DEDUCT.repayTxnModel+"】");` |

### 提前还当期-入账分配

> 子决策流（包含 13 个节点），详见对应文档。
