# 借款分期计划计算-等额本息 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 8

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1{"月末调整处理"}
    N2["还款日对日(无需处理)"]
    N3{"还款日是否提前一天"}
    N4["提前还款日处理"]
    N5["end"]
    N6{"月末固定还款日"}
    N7["月末还款日处理"]
    N0 -->|"INPUT.LEND.productConfigs.productGroupTy..."| N1
    N1 -->|"INPUT.LEND.fundConfigs.repayDaySetOfMont..."| N2
    N1 -->|"INPUT.LEND.fundConfigs.repayDaySetOfMont..."| N6
    N2 --> N3
    N3 -->|"INPUT.LEND.fundConfigs.repayDayRelationT..."| N4
    N3 -->|"INPUT.LEND.fundConfigs.repayDayRelationT..."| N5
    N4 --> N5
    N6 -->|"INPUT.LEND.fundConfigs.repayDaySetOfMont..."| N7
    N6 -->|"!INPUT.LEND.fundConfigs.repayDaySetOfMon..."| N3
    N7 --> N3
    N0 -->|"INPUT.LEND.productConfigs.productGroupTy..."| N5
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 开始节点 | 月末调整处理 | `INPUT.LEND.productConfigs.productGroupType == CONSTANTS.LEND.productGroupTypeEnum.ORDER` |
| 月末调整处理 | 还款日对日(无需处理) | `INPUT.LEND.fundConfigs.repayDaySetOfMonthEndConfig.type == "" \|\| INPUT.LEND.fundConfigs.repayDaySetOfMonthEndConfig.type  == CONSTANTS.LEND.repayDayTypeEnum.DAY2DAY;` |
| 月末调整处理 | 月末固定还款日 | `INPUT.LEND.fundConfigs.repayDaySetOfMonthEndConfig.type == CONSTANTS.LEND.repayDayTypeEnum.DAY2DAY_ME;` |
| 还款日是否提前一天 | 提前还款日处理 | `INPUT.LEND.fundConfigs.repayDayRelationToGuest ==  CONSTANTS.LEND.repayDayRelationToGuest.ADVANCE_ONE_DAY;` |
| 还款日是否提前一天 | end | `INPUT.LEND.fundConfigs.repayDayRelationToGuest !=  CONSTANTS.LEND.repayDayRelationToGuest.ADVANCE_ONE_DAY;` |
| 月末固定还款日 | 月末还款日处理 | `INPUT.LEND.fundConfigs.repayDaySetOfMonthEndConfig.loanDay.Contains(ToString(getDayOfDate(INPUT.LEND.lendDate)))  && INPUT.LEND.fundConfigs.containWarrantyFee;` |
| 月末固定还款日 | 还款日是否提前一天 | `!INPUT.LEND.fundConfigs.repayDaySetOfMonthEndConfig.loanDay.Contains(INNER.LEND_TRIAL.lendDate.Day) &&  INPUT.LEND.fundConfigs.containWarrantyFee;` |
| 开始节点 | end | `INPUT.LEND.productConfigs.productGroupType == CONSTANTS.LEND.productGroupTypeEnum.BILL` |

## 节点详情

### 月末调整处理

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 还款日对日(无需处理)

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 还款日是否提前一天

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 提前还款日处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 提前还款日处理 | `from p in OUTPUT.LEND.trialPlans` | `tempStrings.Append("front:"+p.repaymentDate);<br/>p.repaymentDate = p.repaymentDate.AddDays(-1);<br/>tempStrings.Append("back:"+p.repaymentDate);` |

### end

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 月末固定还款日

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 月末还款日处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 月末还款日处理 | `from plan in OUTPUT.LEND.trialPlans` | `// 还款日赋值<br/>plan.repaymentDate = withDayOfDate(plan.repaymentDate,INPUT.LEND.fundConfigs.repayDaySetOfMonthEndConfig.repayDay);` |
