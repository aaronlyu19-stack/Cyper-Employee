# 等额本息按日计息 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 10

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["参数初始化"]
    N2{"应还款日计算"}
    N3[/"首期计算"\]
    N4["首期"]
    N5["结果分期赋值"]
    N6["循环参数增加"]
    N7["小金额特殊重算"]
    N8["中间期"]
    N9["尾期"]
    N0 --> N1
    N1 --> N2
    N2 -->|"INNER.LEND_TRIAL.TEMP.i == 1 && i != INNER.LEND_TR..."| N3
    N2 -->|"i > 1 && i < INNER.LEND_TRIAL.totalStage "| N8
    N2 -->|"i == INNER.LEND_TRIAL.totalStage"| N9
    N3 -->|"INNER.LEND_TRIAL.principal > MIN_RECALC_PRINCIPAL"| N4
    N3 -->|"INNER.LEND_TRIAL.principal <= MIN_RECALC_PRINCIPAL"| N7
    N4 --> N5
    N5 --> N6
    N6 -->|"i <= INNER.LEND_TRIAL.totalStage"| N2
    N7 --> N5
    N8 --> N5
    N9 --> N5
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 应还款日计算 | 首期计算 | `INNER.LEND_TRIAL.TEMP.i == 1 && i != INNER.LEND_TRIAL.totalStage` |
| 应还款日计算 | 中间期 | `i > 1 && i < INNER.LEND_TRIAL.totalStage ` |
| 应还款日计算 | 尾期 | `i == INNER.LEND_TRIAL.totalStage` |
| 首期计算 | 首期 | `INNER.LEND_TRIAL.principal > MIN_RECALC_PRINCIPAL` |
| 首期计算 | 小金额特殊重算 | `INNER.LEND_TRIAL.principal <= MIN_RECALC_PRINCIPAL` |
| 循环参数增加 | 应还款日计算 | `i <= INNER.LEND_TRIAL.totalStage` |

## 节点详情

### 开始节点

- 类型: `START`

### 参数初始化

- 类型: `RULE`，执行模式: `ALL`

**规则集: 参数初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 参数初始化 | `无条件` | `INNER.LEND_TRIAL.TEMP.i = 1;<br/>INNER.LEND_TRIAL.TEMP.leftPrincipal = INNER.LEND_TRIAL.principal;<br/><br/>OUTPUT.LEND.trialPlans.Clear();<br/><br/>INNER.LEND_TRIAL.TEMP.iStagePrincipal = 0;<br/>INNER.LEND_TRIAL.TEMP.iStageInterest = 0;<br/>INNER.LEND_TRIAL.TEMP.iStagePrincipal = 0;<br/>INNER.LEND_TRIAL.TEMP.iRepaymentDate = 0;<br/>TEMP.tempDate = INNER.LEND_TRIAL.lendDate;` |

**规则集: 计划重算前置处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 分期日排序 | `TEMP.recalcRepaymentDates.Count()>0` | `TEMP.tempStrings.Append("等额本息按日计息决策-外部传入还款日:"+tempBoolean);<br/>// 排序<br/>TEMP.recalcRepaymentDates = from repaymentDate in TEMP.recalcRepaymentDates orderby repaymentDate;<br/>tempBoolean = true;` |
| _(else)_ | | `TEMP.tempStrings.Append("等额本息按日计息决策-计算每期还款日:"+tempBoolean);<br/>tempBoolean = false;` |
| 参数校验 | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Count()>0<br/>&& INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Count()<br/>!= INNER.LEND_TRIAL.totalStage + 1` | `TEMP.tempStrings.Append("等额本息按日计息决策-外部传入还款日异常,主动报错");<br/>// 主动报错<br/>1/0;` |

### 应还款日计算

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 应还款日计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 外部传入还款日 | `tempBoolean` | `// 外部传入还款日<br/>INNER.LEND_TRIAL.TEMP.iRepaymentDate = INNER.LEND_TRIAL.TEMP.recalcRepaymentDates[i];` |
| 应还款日计算 | `!tempBoolean` | `// 计算每期还款日<br/>INNER.LEND_TRIAL.TEMP.iRepaymentDate = INNER.LEND_TRIAL.lendDate.AddMonths(i);` |

### 首期计算

- 类型: `SCRIPT`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 首期

- 类型: `RULE`，执行模式: `ALL`

**规则集: 首期** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 首期 | `// 外部传入还款日<br/>tempBoolean` | `// 计息天数(当期还款日-上一期日期)<br/>calcInterestDays = getDiffDays(INNER.LEND_TRIAL.TEMP.recalcRepaymentDates[0],TEMP.iRepaymentDate);<br/>// 首期利息 = 剩余本金 * 日利率 * 实际占用天数<br/>roundSupport = TEMP.leftPrincipal * INNER.LEND_TRIAL.dayRate * calcInterestDays;<br/>TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/>// 首期本金 = PMT - 首期按日利息<br/>TEMP.iStagePrincipal = TEMP.stageAmount - TEMP.iStageInterest;<br/><br/>// 实际计息天数(当期还款日-借款日)<br/>calcInterestDays = getDiffDays(INNER.LEND_TRIAL.lendDate,TEMP.iRepaymentDate);<br/>// 重算实际首期利息 = 剩余本金 * 日利率 * 实际占用天数<br/>roundSupport = TEMP.leftPrincipal * INNER.LEND_TRIAL.dayRate * calcInterestDays;<br/>TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/><br/>// 每期总金额 = 标准PMT<br/>TEMP.iStageAmount = TEMP.stageAmount;` |
| // 自行计算还款日 | `!tempBoolean` | `// 计息天数(当期还款日-上一期日期)<br/>calcInterestDays = getDiffDays(INNER.LEND_TRIAL.lendDate,TEMP.iRepaymentDate);<br/>// 首期按日利息 = 剩余本金 * 日利率 * 实际占用天数<br/>roundSupport = TEMP.leftPrincipal * INNER.LEND_TRIAL.dayRate * calcInterestDays;<br/>TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/>// 首期本金 = PMT - 首期按日利息<br/>TEMP.iStagePrincipal = TEMP.stageAmount - TEMP.iStageInterest;<br/><br/>// 当期总金额 = 标准PMT<br/>TEMP.iStageAmount = TEMP.stageAmount;` |

**规则集: 结果处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 结果处理 | `无条件` | `// 剩余本金 = 总本金 - 当期本金<br/>TEMP.leftPrincipal -= TEMP.iStagePrincipal;<br/>// 暂存当期应还款日<br/>TEMP.tempDate = TEMP.iRepaymentDate;` |

### 结果分期赋值

- 类型: `RULE`，执行模式: `ALL`

**规则集: 结果分期赋值** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 结果分期赋值 | `无条件` | `// 结果赋值<br/>OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = iStagePrincipal,<br/>    interest = iStageInterest,<br/>    originalPrincipal = iStagePrincipal,<br/>    originalInterest = iStageInterest,<br/>    repaymentDate = iRepaymentDate,<br/>    stageNo = i<br/>});` |

### 循环参数增加

- 类型: `RULE`，执行模式: `ALL`

**规则集: 循环参数增加** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 循环参数增加 | `无条件` | `i+=1;` |

### 小金额特殊重算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 小金额特殊重算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 小金额特殊重算 | `无条件` | `// 计息天数(当期还款日-上一期日期)<br/>calcInterestDays = getDiffDays(INNER.LEND_TRIAL.lendDate,TEMP.iRepaymentDate);<br/>// 首期本金 = 剩余总本金<br/>TEMP.iStagePrincipal = TEMP.leftPrincipal;<br/>// 重算首期利息 = 剩余本金 * 日利率 * 实际占用天数<br/>roundSupport = TEMP.leftPrincipal * INNER.LEND_TRIAL.dayRate * calcInterestDays;<br/>TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/>// 当期总金额 = 当期本金 + 当期利息<br/>TEMP.iStageAmount = TEMP.iStagePrincipal + TEMP.iStageInterest;<br/>// 下一期总金额 = 0,金额全放第一期<br/>TEMP.iStageAmount = 0<br/>// 剩余本金 = 总本金 - 当期本金<br/>TEMP.leftPrincipal -= TEMP.iStagePrincipal;<br/>// 暂存当期应还款日<br/>TEMP.tempDate = TEMP.iRepaymentDate;` |

### 中间期

- 类型: `RULE`，执行模式: `ALL`

**规则集: 中间期** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 中间期 | `无条件` | `// 计息天数(当期还款日-上一期日期)<br/>calcInterestDays = getDiffDays(TEMP.tempDate,TEMP.iRepaymentDate);<br/>// 当期利息<br/>roundSupport = TEMP.leftPrincipal * INNER.LEND_TRIAL.dayRate * calcInterestDays;<br/>TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/>// 当期本金 = 首期总金额 - 当期利息<br/>TEMP.iStagePrincipal = TEMP.iStageAmount - TEMP.iStageInterest;<br/>// 剩余本金 = 总本金 - 当期本金<br/>TEMP.leftPrincipal -= TEMP.iStagePrincipal;<br/>// 暂存当期应还款日<br/>TEMP.tempDate = TEMP.iRepaymentDate;` |

### 尾期

- 类型: `RULE`，执行模式: `ALL`

**规则集: 尾期** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 尾期 | `无条件` | `// 计息天数(当期还款日-上一期日期)<br/>calcInterestDays = getDiffDays(TEMP.tempDate,TEMP.iRepaymentDate);<br/><br/>// 当期本金 = 剩余本金<br/>TEMP.iStagePrincipal = TEMP.leftPrincipal;<br/>// 当期利息<br/>roundSupport = TEMP.leftPrincipal * INNER.LEND_TRIAL.dayRate * calcInterestDays;<br/>TEMP.iStageInterest = roundHalfUp(roundSupport,0);<br/>// 当期总金额<br/>TEMP.iStageAmount = TEMP.iStagePrincipal + TEMP.iStageInterest;<br/>// 暂存当期应还款日<br/>TEMP.tempDate = TEMP.iRepaymentDate;<br/>` |
