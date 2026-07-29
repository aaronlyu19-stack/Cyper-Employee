# 借款分期计划计算 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 14

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1{"前置处理"}
    N2["放款入账场景"]
    N3{"是否回灌"}
    N4["全回灌"]
    N5[["借款分期计划计算-等额本息 决策流"]]
    N6["End"]
    N7[["借款分期计划计算-本息计算预处理 决策流"]]
    N8[["保费计算 决策流"]]
    N9["回灌本息"]
    N10["试算场景"]
    N11{"是否调用资方试算"}
    N12["调用资方试算"]
    N13[["借款分期计划计算-本息计算预处理 决策流"]]
    N0 --> N1
    N1 -->|"INNER.LEND_TRIAL.bankStagePlans.Count() ..."| N2
    N1 -->|"INNER.LEND_TRIAL.bankStagePlans.Count() ..."| N10
    N2 --> N3
    N3 -->|"INPUT.LEND.fundConfigs.rechargeType == C..."| N4
    N3 -->|"INPUT.LEND.fundConfigs.rechargeType == '..."| N7
    N3 -->|"INPUT.LEND.fundConfigs.rechargeType == C..."| N9
    N4 --> N5
    N5 --> N6
    N7 --> N8
    N8 --> N5
    N9 --> N8
    N10 --> N11
    N11 -->|"// 回灌 且 调资方试算 INPUT.LEND.fundConfigs.rec..."| N12
    N11 -->|"!INPUT.LEND.fundConfigs.capitalLendTrial"| N13
    N12 --> N8
    N13 --> N8
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 前置处理 | 放款入账场景 | `INNER.LEND_TRIAL.bankStagePlans.Count() > 0;` |
| 前置处理 | 试算场景 | `INNER.LEND_TRIAL.bankStagePlans.Count() <= 0;` |
| 是否回灌 | 全回灌 | `INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE` |
| 是否回灌 | 借款分期计划计算-本息计算预处理 决策流 | `INPUT.LEND.fundConfigs.rechargeType == "" \|\| INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.NO_RECHARGE` |
| 是否回灌 | 回灌本息 | `INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.PRINCIPAL_INTEREST_RECHARGE ` |
| 是否调用资方试算 | 调用资方试算 | `// 回灌 且 调资方试算 INPUT.LEND.fundConfigs.rechargeType != CONSTANTS.LEND.rechargeTypeEnum.NO_RECHARGE && INPUT.LEND.fundConfigs.capitalLendTrial` |
| 是否调用资方试算 | 借款分期计划计算-本息计算预处理 决策流 | `!INPUT.LEND.fundConfigs.capitalLendTrial` |

## 节点详情

### 前置处理

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 初始化 | `无条件` | `OUTPUT.LEND.trialPlans.Clear();<br/>tempStrings.Append("开始试算，利率："+INNER.LEND_TRIAL.calcAnnualFeeRate);` |

**规则集: 调用场景** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 放款入账 | `INNER.LEND_TRIAL.bankStagePlans.Count() > 0;` | `INNER.LEND_TRIAL.TEMP.lendtrialScene = lendtrialSceneEnum.放款入账场景` |

### 放款入账场景

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 是否回灌

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 全回灌

- 类型: `RULE`，执行模式: `ALL`

**规则集: 资方无保费** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 回灌本息 | `from d in INNER.LEND_TRIAL.bankStagePlans<br/>where !INPUT.LEND.fundConfigs.containWarrantyFee` | `OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = d.principal,<br/>    interest = d.interest,<br/>    originalPrincipal = d.principal,<br/>    originalInterest = d.interest,<br/>    repaymentDate = d.repaymentDate,<br/>    stageNo = d.stageNo<br/>});` |

**规则集: 资方有保费** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 资方有保费 | `from d in INNER.LEND_TRIAL.bankStagePlans<br/>where INPUT.LEND.fundConfigs.containWarrantyFee` | `OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = d.principal,<br/>    interest = d.interest,<br/>    warrantyFee = d.warrantyFee,<br/>    originalPrincipal = d.principal,<br/>    originalInterest = d.interest,<br/>    originalWarrantyFee = d.warrantyFee,<br/>    repaymentDate = d.repaymentDate,<br/>    stageNo = d.stageNo<br/>});` |

### 借款分期计划计算-等额本息 决策流

> 子决策流（包含 8 个节点），详见对应文档。

### End

- 类型: `RULE`，执行模式: `ALL`

**规则集: 响应统一处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 响应统一处理 | `无条件` | `OUTPUT.LEND.calcAnnualFeeRate = INNER.LEND_TRIAL.calcAnnualFeeRate;` |

### 借款分期计划计算-本息计算预处理 决策流

> 子决策流（包含 6 个节点），详见对应文档。

### 保费计算 决策流

> 子决策流（包含 6 个节点），详见对应文档。

### 回灌本息

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 回灌本息 | `from d in INNER.LEND_TRIAL.bankStagePlans` | `OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = d.principal,<br/>    interest = d.interest,<br/>    originalPrincipal = d.principal,<br/>    originalInterest = d.interest,<br/>    repaymentDate = d.repaymentDate,<br/>    stageNo = d.stageNo<br/>});` |

### 试算场景

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 是否调用资方试算

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 调用资方试算

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 调用资方试算 | `无条件` | `// 远程调用资方试算<br/>INNER.LEND_TRIAL.bankStagePlans = fundCoreTrial(INNER.LEND_TRIAL);<br/>// 结果排序<br/>INNER.LEND_TRIAL.bankStagePlans = from bankPlan in INNER.LEND_TRIAL.bankStagePlans orderby bankPlan.stageNo` |

**规则集: 结果赋值** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 结果赋值 | `from bankPlan in INNER.LEND_TRIAL.bankStagePlans` | `OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with {<br/>    principal = bankPlan.principal,<br/>    originalPrincipal = bankPlan.principal,<br/>    interest = bankPlan.interest,<br/>    originalInterest = bankPlan.interest,<br/>	warrantyFee = bankPlan.warrantyFee,<br/>	originalWarrantyFee = bankPlan.warrantyFee,<br/>    repaymentDate = bankPlan.repaymentDate,<br/>    stageNo = bankPlan.stageNo<br/>});` |

**规则集: 中间变量处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 结果赋值后清空中间变量 | `无条件` | `INNER.LEND_TRIAL.bankStagePlans.Clear();` |

### 借款分期计划计算-本息计算预处理 决策流

> 子决策流（包含 6 个节点），详见对应文档。
