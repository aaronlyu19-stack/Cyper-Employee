# 优惠券-优惠券通用处理流程 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 16

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1{"调用场景"}
    N2{"是否通用流程"}
    N3{"判断扣款方式"}
    N4["资金方扣款"]
    N5["返现处理"]
    N6["两方代扣"]
    N7{"是否回灌计划"}
    N8[/"循环初始化"\]
    N9["返现判断"]
    N10[/"循环参数增加"\]
    N11{"券处理"}
    N12["减免处理"]
    N13["三方/四方分账"]
    N14["代收转代付"]
    N15["试算阶段"]
    N0 --> N1
    N1 -->|"INNER.LEND_TRIAL.TEMP.lendTrialScene == ..."| N2
    N1 -->|"INNER.LEND_TRIAL.TEMP.lendTrialScene != ..."| N15
    N2 -->|"INPUT.LEND.coupon.useConditions.rebate"| N3
    N2 -->|"!INPUT.LEND.coupon.useConditions.rebate"| N12
    N3 -->|"INPUT.LEND.fundConfigs.assetRepayChannel..."| N4
    N3 -->|"INPUT.LEND.fundConfigs.assetRepayChannel..."| N6
    N3 -->|"INPUT.LEND.fundConfigs.assetRepayChannel..."| N13
    N3 -->|"INPUT.LEND.fundConfigs.assetRepayChannel..."| N14
    N3 -->|"INPUT.LEND.fundConfigs.assetRepayChannel..."| N5
    N4 --> N5
    N6 --> N7
    N7 -->|"INPUT.LEND.bankStagePlans.Count()>0"| N8
    N7 -->|"INPUT.LEND.bankStagePlans.Count()==0"| N5
    N8 --> N9
    N9 --> N10
    N10 -->|"i >= INNER.LEND_TRIAL.totalStage"| N11
    N10 -->|"i < INNER.LEND_TRIAL.totalStage"| N9
    N11 -->|"tempBoolean"| N5
    N11 -->|"tempBoolean"| N12
    N13 --> N7
    N14 --> N12
    N15 --> N12
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 调用场景 | 是否通用流程 | `INNER.LEND_TRIAL.TEMP.lendTrialScene == lendTrialSceneEnum.放款入账场景` |
| 调用场景 | 试算阶段 | `INNER.LEND_TRIAL.TEMP.lendTrialScene != lendTrialSceneEnum.放款入账场景` |
| 是否通用流程 | 判断扣款方式 | `INPUT.LEND.coupon.useConditions.rebate` |
| 是否通用流程 | 减免处理 | `!INPUT.LEND.coupon.useConditions.rebate` |
| 判断扣款方式 | 资金方扣款 | `INPUT.LEND.fundConfigs.assetRepayChannel == CONSTANTS.assetRepayChannelEnum.资金方扣款;` |
| 判断扣款方式 | 两方代扣 | `INPUT.LEND.fundConfigs.assetRepayChannel == CONSTANTS.assetRepayChannelEnum.两方代扣;` |
| 判断扣款方式 | 三方/四方分账 | `INPUT.LEND.fundConfigs.assetRepayChannel == CONSTANTS.assetRepayChannelEnum.三方分账;` |
| 判断扣款方式 | 代收转代付 | `INPUT.LEND.fundConfigs.assetRepayChannel == CONSTANTS.assetRepayChannelEnum.代收转代付;` |
| 判断扣款方式 | 返现处理 | `INPUT.LEND.fundConfigs.assetRepayChannel == "";` |
| 是否回灌计划 | 循环初始化 | `INPUT.LEND.bankStagePlans.Count()>0` |
| 是否回灌计划 | 返现处理 | `INPUT.LEND.bankStagePlans.Count()==0` |
| 循环参数增加 | 券处理 | `i >= INNER.LEND_TRIAL.totalStage` |
| 循环参数增加 | 返现判断 | `i < INNER.LEND_TRIAL.totalStage` |
| 券处理 | 返现处理 | `tempBoolean` |
| 券处理 | 减免处理 | `tempBoolean` |

## 节点详情

### 调用场景

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 是否通用流程

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 判断扣款方式

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 资金方扣款

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 返现处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 返现处理 | `from plan in OUTPUT.LEND.trialPlans` | `// 还原券优惠金额<br/>plan.principal += plan.couponPrincipal;<br/>plan.interest += plan.couponInterest;<br/>plan.warrantyFee += plan.couponWarrantyFee;<br/>// 返现金额赋值<br/>plan.schdTotRebatePrincipal = plan.couponPrincipal;<br/>plan.schdTotRebateInterest = plan.couponInterest;<br/>plan.schdTotRebateWarrantyFee = plan.couponWarrantyFee;<br/>// 优惠金额归零<br/>plan.couponPrincipal = 0;<br/>plan.couponInterest = 0;<br/>plan.couponWarrantyFee = 0;<br/>// 返现类型<br/>OUTPUT.LEND.couponEffectiveType = CONSTANTS.LEND.coupon.couponEffectiveTypeEnum.返现;` |

### 两方代扣

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 是否回灌计划

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 循环初始化

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 返现判断

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 返现判断（全回灌） | `// 任意分期金额小于资方金额，则返现<br/>INPUT.LEND.fundConfigs.rechargeType == rechargeTypeEnum.ALL_RECHARGE<br/>&&<br/>OUTPUT.LEND.trialPlans[i].amount <<br/>INPUT.LEND.bankStagePlans[i].amount;` | `tempBoolean = true;` |
| 返现判断（非全回灌，只比较本息） | `// 任意分期金额小于资方金额，则返现<br/>INPUT.LEND.fundConfigs.rechargeType != rechargeTypeEnum.ALL_RECHARGE<br/>&&<br/>OUTPUT.LEND.trialPlans[i].principal + OUTPUT.LEND.trialPlans[i].interest <<br/>INPUT.LEND.bankStagePlans[i].principal + INPUT.LEND.bankStagePlans[i].interest` | `tempBoolean = true;` |

### 循环参数增加

- 类型: `SCRIPT`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 券处理

- 类型: `RULE`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 减免处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 减免处理 | `无条件` | `// 返现类型<br/>OUTPUT.LEND.couponEffectiveType = CONSTANTS.LEND.coupon.couponEffectiveTypeEnum.减免;` |

### 三方/四方分账

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 代收转代付

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 试算阶段

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_
