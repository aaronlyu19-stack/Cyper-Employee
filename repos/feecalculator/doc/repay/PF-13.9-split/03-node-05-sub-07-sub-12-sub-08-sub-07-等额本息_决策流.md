# 等额本息 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 8

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["等额本息"]
    N2[/"参数初始化"\]
    N3{"分期循环处理"}
    N4["等额本息计算并赋值-非最后一期"]
    N5["结果分期赋值"]
    N6[/"循环参数增加"\]
    N7["等额本息计算赋值-最后一期"]
    N0 --> N1
    N1 --> N2
    N2 --> N3
    N3 -->|"i != INNER.LEND_TRIAL.totalStage"| N4
    N3 -->|"i == INNER.LEND_TRIAL.totalStage"| N7
    N4 --> N5
    N5 --> N6
    N6 -->|"i <= INNER.LEND_TRIAL.totalStage"| N3
    N7 --> N5
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 分期循环处理 | 等额本息计算并赋值-非最后一期 | `i != INNER.LEND_TRIAL.totalStage` |
| 分期循环处理 | 等额本息计算赋值-最后一期 | `i == INNER.LEND_TRIAL.totalStage` |
| 循环参数增加 | 分期循环处理 | `i <= INNER.LEND_TRIAL.totalStage` |

## 节点详情

### 开始节点

- 类型: `START`

### 等额本息

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 参数初始化

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 分期循环处理

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 等额本息计算并赋值-非最后一期

- 类型: `RULE`，执行模式: `ALL`

**规则集: 等额本息计算并赋值-非最后一期** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 等额本息计算-非最后一期 | `无条件` | `// 剩余本金<br/>INNER.LEND_TRIAL.TEMP.leftPrincipal -= INNER.LEND_TRIAL.TEMP.iStagePrincipal;<br/>// 当期利息<br/>roundSupport = INNER.LEND_TRIAL.TEMP.leftPrincipal * INNER.LEND_TRIAL.monthRate;<br/>INNER.LEND_TRIAL.TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/>// 当期本金<br/>INNER.LEND_TRIAL.TEMP.iStagePrincipal = INNER.LEND_TRIAL.TEMP.stageAmount - INNER.LEND_TRIAL.TEMP.iStageInterest;<br/>// 每期还款日<br/>INNER.LEND_TRIAL.TEMP.iRepaymentDate = INNER.LEND_TRIAL.lendDate.AddMonths(i);<br/><br/>` |

### 结果分期赋值

- 类型: `RULE`，执行模式: `ALL`

**规则集: 结果分期赋值** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 结果分期赋值 | `无条件` | `// 结果赋值<br/>OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = iStagePrincipal,<br/>    interest = iStageInterest,<br/>    originalPrincipal = iStagePrincipal,<br/>    originalInterest = iStageInterest,<br/>    repaymentDate = iRepaymentDate,<br/>    stageNo = i<br/>});<br/>` |

### 循环参数增加

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 等额本息计算赋值-最后一期

- 类型: `RULE`，执行模式: `ALL`

**规则集: 等额本息赋值-最后一期** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| true | `无条件` | `// 剩余本金<br/>INNER.LEND_TRIAL.TEMP.leftPrincipal -= INNER.LEND_TRIAL.TEMP.iStagePrincipal;<br/>// 当期本金<br/>INNER.LEND_TRIAL.TEMP.iStagePrincipal = INNER.LEND_TRIAL.TEMP.leftPrincipal;<br/>// 当期利息<br/>roundSupport = INNER.LEND_TRIAL.TEMP.leftPrincipal * INNER.LEND_TRIAL.monthRate;<br/>INNER.LEND_TRIAL.TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/>// 每期还款日<br/>INNER.LEND_TRIAL.TEMP.iRepaymentDate = INNER.LEND_TRIAL.lendDate.AddMonths(i);` |
