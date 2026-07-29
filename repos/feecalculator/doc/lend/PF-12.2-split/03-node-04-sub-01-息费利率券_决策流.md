# 息费利率券 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 17

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["息费利率券"]
    N2{"试算数据备份"}
    N3["利率指定"]
    N4{"利率兜底处理"}
    N5["试算前置处理"]
    N6[["借款分期计划计算 决策流"]]
    N7["开始计算优惠成分"]
    N8[/"循环参数初始化"\]
    N9{"计算优惠成分"}
    N10["只优惠保费"]
    N11[/"循环参数增加"\]
    N12["只优惠利息"]
    N13["入账场景-前置处理"]
    N14[["借款分期计划计算 决策流"]]
    N15["入账场景-后置处理"]
    N16["利率打折"]
    N0 --> N1
    N1 --> N2
    N2 -->|"INPUT.LEND.coupon.useConditions.offerTyp..."| N3
    N2 -->|"INPUT.LEND.coupon.useConditions.offerTyp..."| N16
    N3 --> N4
    N4 -->|"!(INPUT.LEND.fundConfigs.rechargeType ==..."| N5
    N4 -->|"INPUT.LEND.fundConfigs.rechargeType == C..."| N13
    N5 --> N6
    N6 --> N7
    N7 --> N8
    N8 --> N9
    N9 -->|"INPUT.LEND.fundConfigs.containWarrantyFe..."| N10
    N9 -->|"!INPUT.LEND.fundConfigs.containWarrantyF..."| N12
    N10 --> N11
    N11 -->|"TEMP.i <= INNER.LEND_TRIAL.totalStage"| N9
    N12 --> N11
    N13 --> N14
    N14 --> N15
    N15 --> N7
    N16 --> N4
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 试算数据备份 | 利率指定 | `INPUT.LEND.coupon.useConditions.offerType=="FEERATE_DESIGN"` |
| 试算数据备份 | 利率打折 | `INPUT.LEND.coupon.useConditions.offerType=="FEERATE_OUT"` |
| 利率兜底处理 | 试算前置处理 | `!(INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.bankStagePlans.Count() > 0)` |
| 利率兜底处理 | 入账场景-前置处理 | `INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.bankStagePlans.Count() > 0` |
| 计算优惠成分 | 只优惠保费 | `INPUT.LEND.fundConfigs.containWarrantyFee` |
| 计算优惠成分 | 只优惠利息 | `!INPUT.LEND.fundConfigs.containWarrantyFee` |
| 循环参数增加 | 计算优惠成分 | `TEMP.i <= INNER.LEND_TRIAL.totalStage` |

## 节点详情

### 息费利率券

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 息费利率券 | `无条件` | `TEMP.logRecords.Append("【开始息费折扣券计算】");` |

### 试算数据备份

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 试算数据备份至中间表1** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 清空试算数据备份 | `TEMP.trialPlans.Count()>0` | `TEMP.trialPlans.Clear();` |
| 试算原始数据备份 | `from plan in OUTPUT.LEND.trialPlans` | `TEMP.trialPlans.Append(TEMP.trialPlans with{<br/>    principal = plan.principal,<br/>    interest = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    originalPrincipal = plan.originalPrincipal,<br/>    originalInterest = plan.originalInterest,<br/>    originalWarrantyFee = plan.originalWarrantyFee,<br/>    couponPrincipal = plan.couponPrincipal,<br/>    couponInterest = plan.couponInterest,<br/>    couponWarrantyFee = plan.couponWarrantyFee,<br/>    adjustPrincipal = plan.adjustPrincipal,<br/>    adjustInterest = plan.adjustInterest,<br/>    adjustWarrantyFee = plan.adjustWarrantyFee,<br/>    stageNo = plan.stageNo,<br/>    repaymentDate = plan.repaymentDate<br/>});` |

### 利率指定

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 利率指定 | `无条件` | `TEMP.calcAnnualFeeRate = Min(INPUT.LEND.coupon.useConditions.fixedRate,INNER.LEND_TRIAL.calcAnnualFeeRate);<br/><br/>TEMP.logRecords.Append("【利率券-固定利率:"+TEMP.calcAnnualFeeRate+"】");` |

### 利率兜底处理

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 以资金成本兜底 | `INPUT.LEND.fundConfigs.capitalIRR > 0 &&<br/>INPUT.LEND.fundConfigs.capitalIRR > TEMP.calcAnnualFeeRate` | `TEMP.calcAnnualFeeRate = INPUT.LEND.fundConfigs.capitalIRR;<br/><br/>TEMP.logRecords.Append("【利率券最终利率："+TEMP.calcAnnualFeeRate+"】");` |

### 试算前置处理

- 类型: `RULE`，执行模式: `ALL`

**规则集: 利率重置** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 利率重置 | `无条件` | `// 券后利率<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = TEMP.calcAnnualFeeRate` |

### 借款分期计划计算 决策流

> 子决策流（包含 14 个节点），详见对应文档。

### 开始计算优惠成分

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 循环参数初始化

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 计算优惠成分

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 获取当前分期原始数据** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 获取当前分期原始数据 | `from plan in TEMP.trialPlans<br/>where plan.stageNo == TEMP.i` | `TEMP.iStageInterest = plan.originalInterest;<br/>TEMP.iStagePrincipal = plan.originalPrincipal;<br/>TEMP.iStageWarrantyFee = plan.originalWarrantyFee;<br/>TEMP.iStageAmount = plan.originalAmount;<br/>TEMP.iRepaymentDate = plan.repaymentDate;` |

### 只优惠保费

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 只优惠保费 | `无条件` | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i<br/>update {<br/>    plan.originalPrincipal = plan.principal;<br/>    plan.originalWarrantyFee = plan.warrantyFee + Max(TEMP.iStageAmount - plan.amount,0);<br/>    plan.couponWarrantyFee = Max(TEMP.iStageAmount - plan.amount,0);<br/>}` |

### 循环参数增加

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 只优惠利息

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 只优惠利息 | `无条件` | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i<br/>update {<br/>    plan.originalPrincipal = plan.principal;<br/>    plan.originalInterest = plan.interest + Max(TEMP.iStageAmount - plan.amount,0);<br/>    plan.couponInterest = Max(TEMP.iStageAmount - plan.amount,0);<br/>}` |

### 入账场景-前置处理

- 类型: `RULE`，执行模式: `ALL`

**规则集: 利率重置** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 利率重置 | `无条件` | `// 用户定价<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = INPUT.LEND.annualFeeRate;` |
| 回灌数据清空 | `无条件` | `INNER.LEND_TRIAL.bankStagePlans.Clear();` |

### 借款分期计划计算 决策流

> 子决策流（包含 14 个节点），详见对应文档。

### 入账场景-后置处理

- 类型: `RULE`，执行模式: `ALL`

**规则集: 券前计划备份（Output->Temp.trialPlansBackup）** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 备份表清空 | `无条件` | `TEMP.trialPlansBackup.Clear();` |
| 券前计划备份至中间表2 | `from plan in OUTPUT.LEND.trialPlans` | `TEMP.trialPlansBackup.Append(TEMP.trialPlansBackup with{<br/>    principal = plan.principal,<br/>    interest = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    originalPrincipal = plan.originalPrincipal,<br/>    originalInterest = plan.originalInterest,<br/>    originalWarrantyFee = plan.originalWarrantyFee,<br/>    couponPrincipal = plan.couponPrincipal,<br/>    couponInterest = plan.couponInterest,<br/>    couponWarrantyFee = plan.couponWarrantyFee,<br/>    adjustPrincipal = plan.adjustPrincipal,<br/>    adjustInterest = plan.adjustInterest,<br/>    adjustWarrantyFee = plan.adjustWarrantyFee,<br/>    stageNo = plan.stageNo,<br/>    repaymentDate = plan.repaymentDate<br/>});` |

**规则集: 试算数据重新拉回OUTPUT表** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| Output清空 | `无条件` | `OUTPUT.LEND.trialPlans.Clear();` |
| 试算计划（即资方回灌计划）重新拉回OUTPUT表 | `from plan in TEMP.trialPlans` | `OUTPUT.LEND.trialPlans.Append(OUTPUT.LEND.trialPlans with{<br/>    principal = plan.principal,<br/>    interest = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    originalPrincipal = plan.originalPrincipal,<br/>    originalInterest = plan.originalInterest,<br/>    originalWarrantyFee = plan.originalWarrantyFee,<br/>    couponPrincipal = plan.couponPrincipal,<br/>    couponInterest = plan.couponInterest,<br/>    couponWarrantyFee = plan.couponWarrantyFee,<br/>    adjustPrincipal = plan.adjustPrincipal,<br/>    adjustInterest = plan.adjustInterest,<br/>    adjustWarrantyFee = plan.adjustWarrantyFee,<br/>    stageNo = plan.stageNo,<br/>    repaymentDate = plan.repaymentDate<br/>});` |

**规则集: 中间表2数据(券前计划)拉回中间表1** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 中间表1数据清空 | `无条件` | `TEMP.trialPlans.Clear();` |
| 中间表2数据(券前计划)拉回中间表1 | `from plan in TEMP.trialPlansBackup` | `TEMP.trialPlans.Append(TEMP.trialPlans with{<br/>    principal = plan.principal,<br/>    interest = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    originalPrincipal = plan.originalPrincipal,<br/>    originalInterest = plan.originalInterest,<br/>    originalWarrantyFee = plan.originalWarrantyFee,<br/>    couponPrincipal = plan.couponPrincipal,<br/>    couponInterest = plan.couponInterest,<br/>    couponWarrantyFee = plan.couponWarrantyFee,<br/>    adjustPrincipal = plan.adjustPrincipal,<br/>    adjustInterest = plan.adjustInterest,<br/>    adjustWarrantyFee = plan.adjustWarrantyFee,<br/>    stageNo = plan.stageNo,<br/>    repaymentDate = plan.repaymentDate<br/>});` |

**规则集: 利率处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 利率处理 | `无条件` | `// 券后利率<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = TEMP.calcAnnualFeeRate` |

### 利率打折

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算折扣后利率 | `无条件` | `// 利率折扣<br/>TEMP.discount = ToDecimal(1 - INPUT.LEND.coupon.useConditions.discountRatioValue);<br/>// 折扣后利率<br/>TEMP.calcAnnualFeeRate = ToDecimal(TEMP.discount * INNER.LEND_TRIAL.calcAnnualFeeRate);<br/>// 最小利率兜底<br/>TEMP.calcAnnualFeeRate = Max(TEMP.calcAnnualFeeRate,INPUT.LEND.coupon.useConditions.discountRatioLimitValue);<br/><br/>TEMP.logRecords.Append("【利率券-利率打折:"+TEMP.calcAnnualFeeRate+"】");` |
