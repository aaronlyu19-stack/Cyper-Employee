# 借款分期计划计算-本息计算预处理 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 6

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1[/"预处理"\]
    N2{"是否有保费"}
    N3["本息费率预处理"]
    N4[["本息计算 决策流"]]
    N5["结果处理"]
    N0 --> N1
    N1 --> N2
    N2 -->|"INPUT.LEND.fundConfigs.containWarrantyFe..."| N3
    N2 -->|"!INPUT.LEND.fundConfigs.containWarrantyF..."| N4
    N3 --> N4
    N4 --> N5
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 是否有保费 | 本息费率预处理 | `INPUT.LEND.fundConfigs.containWarrantyFee` |
| 是否有保费 | 本息计算 决策流 | `!INPUT.LEND.fundConfigs.containWarrantyFee` |

## 节点详情

### 预处理

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 是否有保费

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 本息费率预处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 本息费率预处理 | `无条件` | `INNER.LEND_TRIAL.calcAnnualFeeRate = INPUT.LEND.fundConfigs.capitalIRR` |

### 本息计算 决策流

> 子决策流（包含 6 个节点），详见对应文档。

### 结果处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 结果处理 | `无条件` | `INNER.LEND_TRIAL.calcAnnualFeeRate = tempDecimal;` |
