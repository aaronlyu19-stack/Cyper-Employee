# 保费计算 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 6

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1{"是否需计算保费"}
    N2["数禾计算-预处理"]
    N3[["本息计算 决策流"]]
    N4["保费计算&&结果赋值"]
    N5["end"]
    N0 -->|"INPUT.LEND.fundConfigs.containWarrantyFe..."| N1
    N0 -->|"!INPUT.LEND.fundConfigs.containWarrantyF..."| N5
    N1 -->|"// 非全回灌 或 非资方试算 !( INPUT.LEND.fundConfig..."| N2
    N1 -->|"// 资方试算 且 全回灌 INPUT.LEND.fundConfigs.cap..."| N5
    N2 --> N3
    N3 --> N4
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 开始节点 | 是否需计算保费 | `INPUT.LEND.fundConfigs.containWarrantyFee` |
| 开始节点 | end | `!INPUT.LEND.fundConfigs.containWarrantyFee` |
| 是否需计算保费 | 数禾计算-预处理 | `// 非全回灌 或 非资方试算 !( INPUT.LEND.fundConfigs.capitalLendTrial  && INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE ) ` |
| 是否需计算保费 | end | `// 资方试算 且 全回灌 INPUT.LEND.fundConfigs.capitalLendTrial  && INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE;` |

## 节点详情

### 是否需计算保费

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 数禾计算-预处理

- 类型: `RULE`，执行模式: `ALL`

**规则集: 预处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 费率重置 | `无条件` | `// 按总费率重新计算金额<br/>tempDecimal = INNER.LEND_TRIAL.calcAnnualFeeRate;<br/>// 变量初始化<br/>INNER.LEND_TRIAL.TEMP.trialPlansBackup.Clear();` |
| 暂存本息 | `from outPlan in OUTPUT.LEND.trialPlans` | `INNER.LEND_TRIAL.TEMP.trialPlansBackup.Append(INNER.LEND_TRIAL.TEMP.trialPlansBackup with{<br/>    principal = outPlan.principal,<br/>    originalPrincipal = outPlan.originalPrincipal,<br/>    interest = outPlan.interest,<br/>    originalInterest = outPlan.originalInterest,<br/>    stageNo = outPlan.stageNo,<br/>    repaymentDate = outPlan.repaymentDate<br/>});<br/>` |

### 本息计算 决策流

> 子决策流（包含 6 个节点），详见对应文档。

### 保费计算&&结果赋值

- 类型: `RULE`，执行模式: `ALL`

**规则集: 保费计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 保费计算 | `from n in 1..OUTPUT.LEND.trialPlans.Count()<br/>let index = n - 1` | `// 每期保费<br/>tempIntegers[index] = Max(OUTPUT.LEND.trialPlans[index].amount - INNER.LEND_TRIAL.TEMP.trialPlansBackup[index].amount,0);<br/>// 中间对象赋值<br/>INNER.LEND_TRIAL.TEMP.trialPlansBackup[index].warrantyFee = tempIntegers[index];<br/>INNER.LEND_TRIAL.TEMP.trialPlansBackup[index].originalWarrantyFee = tempIntegers[index];` |

**规则集: 结果赋值** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 初始化 | `无条件` | `OUTPUT.LEND.trialPlans.Clear()` |
| 分期赋值 | `from outPlan in INNER.LEND_TRIAL.TEMP.trialPlansBackup` | `OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = outPlan.principal,<br/>    originalPrincipal = outPlan.originalPrincipal,<br/>    interest = outPlan.interest,<br/>    originalInterest = outPlan.originalInterest,<br/>    warrantyFee = outPlan.warrantyFee,<br/>    originalWarrantyFee = outPlan.originalWarrantyFee,<br/>    stageNo = outPlan.stageNo,<br/>    repaymentDate = outPlan.repaymentDate<br/>});` |
| 实际年化处理 | `无条件` | `INNER.LEND_TRIAL.calcAnnualFeeRate = tempDecimal;` |

### end

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_
