# 成分调整-尾差处理(灵活还款) 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 2

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["成分调整-尾差处理(灵活还款)"]
    N0 --> N1
```

## 节点详情

### 开始节点

- 类型: `START`

### 成分调整-尾差处理(灵活还款)

- 类型: `RULE`，执行模式: `ALL`

**规则集: 成分调整-尾差处理(灵活还款)** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 资方本息统计 | `from bank in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankRechargeTotAmt += <br/>bank.componentAmountMap.PRINCIPAL.repayAmount + bank.componentAmountMap.FEE.repayAmount<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankRechargeTotPrincipal +=<br/>bank.componentAmountMap.PRINCIPAL.repayAmount` |
| 尾差处理 | `无条件` | `//尾差判断条件 1.资方本次实还本金 = 客户账剩余本金 2.资方回灌本息 > 扣款总金额<br/>from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where ToInteger(bankPlan.stageNo) == ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo)<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankRechargeTotPrincipal == <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.origUnpaidTotPrin<br/>and <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.bankRechargeTotAmt > INNER.REPAY_EARLYSETTLE.repayAmount<br/>update {<br/>	bankPlan.componentAmountMap.PRINCIPAL.amount = bankPlan.componentAmountMap.PRINCIPAL.amount<br/>	bankPlan.componentAmountMap.PRINCIPAL.repayAmount = bankPlan.componentAmountMap.PRINCIPAL.repayAmount<br/>	bankPlan.componentAmountMap.FEE.amount = bankPlan.componentAmountMap.FEE.amount - (bankPlan.componentAmountMap.FEE.repayAmount - INNER.REPAY_EARLYSETTLE.repayAmount + bankPlan.componentAmountMap.PRINCIPAL.repayAmount)<br/>	bankPlan.componentAmountMap.FEE.repayAmount = INNER.REPAY_EARLYSETTLE.repayAmount - bankPlan.componentAmountMap.PRINCIPAL.repayAmount<br/>}` |
