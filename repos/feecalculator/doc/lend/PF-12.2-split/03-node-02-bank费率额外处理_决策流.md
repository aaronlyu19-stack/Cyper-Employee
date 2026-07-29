# bank费率额外处理 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 10

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["bank费率额外处理"]
    N2["获取配置中的bank"]
    N3{"获取配置bank"}
    N4[" 设置试算费率"]
    N5[/"循环参数初始化"\]
    N6["计算每期应还"]
    N7[/"循环参数增加"\]
    N8[["IRR函数实现 决策流"]]
    N9["irr计算结果赋值"]
    N0 --> N1
    N1 -->|"TEMP.lendTrialScene == CONSTANTS.LEND.le..."| N2
    N2 -->|"TEMP.tempStrings.Contains(INPUT.LEND.ban..."| N3
    N3 -->|"TEMP.tempString == CONSTANTS.LEND.loanCa..."| N4
    N3 -->|"TEMP.tempString == CONSTANTS.LEND.loanCa..."| N5
    N5 --> N6
    N6 --> N7
    N7 -->|"TEMP.i <= INPUT.LEND.totalStage"| N6
    N7 -->|"TEMP.i > INPUT.LEND.totalStage"| N8
    N8 --> N9
    N9 --> N4
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| bank费率额外处理 | 获取配置中的bank | `TEMP.lendTrialScene == CONSTANTS.LEND.lendTrialSceneEnum.放款入账场景` |
| 获取配置中的bank | 获取配置bank | `TEMP.tempStrings.Contains(INPUT.LEND.bank)` |
| 获取配置bank |  设置试算费率 | `TEMP.tempString == CONSTANTS.LEND.loanCalcType.IRR` |
| 获取配置bank | 循环参数初始化 | `TEMP.tempString == CONSTANTS.LEND.loanCalcType.APR` |
| 循环参数增加 | 计算每期应还 | `TEMP.i <= INPUT.LEND.totalStage` |
| 循环参数增加 | IRR函数实现 决策流 | `TEMP.i > INPUT.LEND.totalStage` |

## 节点详情

### bank费率额外处理

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 获取配置中的bank

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 清空tempStrings | `无条件` | `TEMP.tempStrings.Clear();` |
| 获取配置中的bank | `from c in CONFIGS.LEND.extraDealBankConfig` | `TEMP.tempStrings.Append(c.bank);` |

### 获取配置bank

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 获取配置值 | `from c in CONFIGS.LEND.extraDealBankConfig<br/>where c.bank == INPUT.LEND.bank && (c.assetId == "" \|\| c.assetId ==INPUT.LEND.assetId)` | `TEMP.tempString = c.valType;<br/>TEMP.tempDecimal = c.value;` |

###  设置试算费率

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
|  设置试算费率 | `TEMP.tempDecimal < INNER.LEND_TRIAL.calcAnnualFeeRate` | `TEMP.logRecords.Append(INPUT.LEND.assetId + "执行资方上限兜底，单位："+TEMP.tempString+"，上限值："+TEMP.tempDecimal+",当前值："+INNER.LEND_TRIAL.calcAnnualFeeRate)<br/><br/>TEMP.tempStrings.Clear();<br/>INNER.LEND_TRIAL.principal = INPUT.LEND.principal;<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = Min(TEMP.tempDecimal,INNER.LEND_TRIAL.calcAnnualFeeRate);<br/><br/>` |

### 循环参数初始化

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 计算每期应还

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算每期应还 | `无条件` | `TEMP.amountList.Append(<br/>    ToInteger(INNER.LEND_TRIAL.principal*TEMP.tempDecimal/CONSTANTS.MONTHS_OF_YEAR + <br/>    INNER.LEND_TRIAL.principal/INPUT.LEND.totalStage)<br/>);` |

### 循环参数增加

- 类型: `SCRIPT`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### IRR函数实现 决策流

> 子决策流（包含 10 个节点），详见对应文档。

### irr计算结果赋值

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| irr计算结果赋值 | `无条件` | `TEMP.tempDecimal = roundHalfUp(irr,6);;` |
