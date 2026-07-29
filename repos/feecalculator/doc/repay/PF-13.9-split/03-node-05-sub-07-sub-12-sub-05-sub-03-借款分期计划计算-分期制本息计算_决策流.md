# 借款分期计划计算-分期制本息计算 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 8

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["首期还款日计算"]
    N2{"首期利息计算"}
    N3[["等额本息 决策流"]]
    N4[/"循环初始化"\]
    N5["交易分期数据调整"]
    N6["单期账单"]
    N7["结果赋值"]
    N0 -->|"INNER.LEND_TRIAL.firstBillRepayDay == Date('0001-0..."| N1
    N0 -->|"INNER.LEND_TRIAL.firstBillRepayDay != Date('0001-0..."| N2
    N1 --> N2
    N2 -->|"INNER.LEND_TRIAL.totalStage > 1"| N3
    N2 -->|"INNER.LEND_TRIAL.totalStage == 1"| N6
    N3 --> N4
    N4 --> N5
    N6 --> N7
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 开始节点 | 首期还款日计算 | `INNER.LEND_TRIAL.firstBillRepayDay == Date("0001-01-01T00:00:00")` |
| 开始节点 | 首期利息计算 | `INNER.LEND_TRIAL.firstBillRepayDay != Date("0001-01-01T00:00:00")` |
| 首期利息计算 | 等额本息 决策流 | `INNER.LEND_TRIAL.totalStage > 1` |
| 首期利息计算 | 单期账单 | `INNER.LEND_TRIAL.totalStage == 1` |

## 节点详情

### 开始节点

- 类型: `START`

### 首期还款日计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 首期还款日计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 当月账单日前（还款日为当月） | `getDayOfDate(INNER.LEND_TRIAL.lendDate) < INPUT.LEND.accountConfigs.outAccountDay` | `firstBillRepayDay = withDayOfDate(INNER.LEND_TRIAL.lendDate,INPUT.LEND.accountConfigs.repayDay)` |
| 当月账单日后（还款日为下月） | `getDayOfDate(INNER.LEND_TRIAL.lendDate) >= INPUT.LEND.accountConfigs.outAccountDay` | `firstBillRepayDay = withDayOfDate(INNER.LEND_TRIAL.lendDate,INPUT.LEND.accountConfigs.repayDay).AddMonths(1);` |
| 还款日在出账日前(跨月，需再加一个月) | `INPUT.LEND.accountConfigs.outAccountDay > INPUT.LEND.accountConfigs.repayDay` | `firstBillRepayDay = firstBillRepayDay.AddMonths(1);` |

### 首期利息计算

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 首期利息计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 首期利息计算 | `无条件` | `// 计息天数<br/>TEMP.calcFeeDays = getDiffDays(INNER.LEND_TRIAL.lendDate,firstBillRepayDay);<br/>// 首期按日计息利息<br/>TEMP.firstPlanInterest = calcFeeByDays(INNER.LEND_TRIAL.principal,INNER.LEND_TRIAL.calcAnnualFeeRate,TEMP.calcFeeDays);` |

### 等额本息 决策流

> 子决策流（包含 8 个节点），详见对应文档。

### 循环初始化

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 交易分期数据调整

- 类型: `RULE`，执行模式: `ALL`

**规则集: 交易分期数据调整** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 交易分期数据调整（首期金额） | `from d in OUTPUT.LEND.trialPlans<br/>where d.stageNo == 1` | `d.originalInterest = TEMP.firstPlanInterest;<br/>d.interest = TEMP.firstPlanInterest;` |
| 交易分期数据调整（还款日） | `from d in OUTPUT.LEND.trialPlans` | `d.repaymentDate = firstBillRepayDay.AddMonths(d.stageNo - 1);` |

### 单期账单

- 类型: `RULE`，执行模式: `ALL`

**规则集: 单期账单** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 单期账单 | `无条件` | `iStageInterest = TEMP.firstPlanInterest;<br/>iStagePrincipal = INNER.LEND_TRIAL.principal;<br/>iRepaymentDate = firstBillRepayDay;<br/>i = INNER.LEND_TRIAL.totalStage;` |

### 结果赋值

- 类型: `RULE`，执行模式: `ALL`

**规则集: 结果赋值** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 结果赋值 | `无条件` | `// 初始化<br/>OUTPUT.LEND.trialPlans.Clear();<br/>// 结果赋值<br/>OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = iStagePrincipal,<br/>    interest = iStageInterest,<br/>    originalPrincipal = iStagePrincipal,<br/>    originalInterest = iStageInterest,<br/>    repaymentDate = iRepaymentDate,<br/>    stageNo = i<br/>});` |
