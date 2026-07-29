# 利率折扣券 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 20

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["利率折扣券"]
    N2{"试算原始数据备份"}
    N3["计算折后利率"]
    N4[["借款分期计划计算 决策流"]]
    N5{"计算券前券后金额"}
    N6["反推IRR"]
    N7[["优惠券-折扣券折扣金额大于面额反推irr 决策流"]]
    N8["设定利率"]
    N9[["借款分期计划计算 决策流"]]
    N10[["优惠券-计算优惠成份 决策流"]]
    N11{"计算券前券后金额"}
    N12[/"循环参数初始化"\]
    N13{"获取当前分期原始数据"}
    N14{"最后一期处理"}
    N15["只有保费处理"]
    N16[/"循环参数增加"\]
    N17["优惠成份不只有保费"]
    N18["非最后一期处理"]
    N19[["优惠券-反推IRR 决策流"]]
    N0 --> N1
    N1 --> N2
    N2 -->|"!(INPUT.LEND.fundConfigs.rechargeType ==..."| N3
    N2 -->|"INPUT.LEND.fundConfigs.rechargeType == C..."| N19
    N3 --> N4
    N4 -->|"INPUT.LEND.coupon.couponType == CONSTANT..."| N5
    N4 -->|"INPUT.LEND.coupon.couponType == CONSTANT..."| N10
    N5 -->|"ToDecimal(TEMP.originTotalAmount - TEMP...."| N6
    N5 -->|"ToDecimal(TEMP.originTotalAmount - TEMP...."| N10
    N6 --> N7
    N7 --> N8
    N8 --> N9
    N9 -->|"INPUT.LEND.fundConfigs.rechargeType == C..."| N10
    N9 -->|"!(INPUT.LEND.fundConfigs.rechargeType ==..."| N11
    N11 -->|"ToDecimal(TEMP.originTotalAmount - TEMP...."| N12
    N11 -->|"ToDecimal(TEMP.originTotalAmount - TEMP...."| N10
    N12 --> N13
    N13 -->|"TEMP.i == INNER.LEND_TRIAL.totalStage"| N14
    N13 -->|"TEMP.i < INNER.LEND_TRIAL.totalStage"| N18
    N14 -->|"INPUT.LEND.coupon.useConditions.effectiv..."| N15
    N14 -->|"!(INPUT.LEND.coupon.useConditions.effect..."| N17
    N15 --> N16
    N16 -->|"TEMP.i <= INNER.LEND_TRIAL.totalStage"| N13
    N16 -->|"TEMP.i > INNER.LEND_TRIAL.totalStage"| N10
    N17 --> N16
    N18 --> N16
    N19 --> N10
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 试算原始数据备份 | 计算折后利率 | `!(INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.bankStagePlans.Count() > 0)` |
| 试算原始数据备份 | 优惠券-反推IRR 决策流 | `INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.bankStagePlans.Count() > 0` |
| 借款分期计划计算 决策流 | 计算券前券后金额 | `INPUT.LEND.coupon.couponType == CONSTANTS.LEND.coupon.couponTypeEnum.INTEREST_DISCOUNT_COUPON` |
| 借款分期计划计算 决策流 | 优惠券-计算优惠成份 决策流 | `INPUT.LEND.coupon.couponType == CONSTANTS.LEND.coupon.couponTypeEnum.INTEREST_RATE_DISCOUNT` |
| 计算券前券后金额 | 反推IRR | `ToDecimal(TEMP.originTotalAmount - TEMP.currentTotalAmount) > INPUT.LEND.coupon.useConditions.redeemAmtMaxLimit` |
| 计算券前券后金额 | 优惠券-计算优惠成份 决策流 | `ToDecimal(TEMP.originTotalAmount - TEMP.currentTotalAmount) <= INPUT.LEND.coupon.useConditions.redeemAmtMaxLimit * 100` |
| 借款分期计划计算 决策流 | 优惠券-计算优惠成份 决策流 | `INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.fundConfigs.capitalLendTrial` |
| 借款分期计划计算 决策流 | 计算券前券后金额 | `!(INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.fundConfigs.capitalLendTrial)` |
| 计算券前券后金额 | 循环参数初始化 | `ToDecimal(TEMP.originTotalAmount - TEMP.currentTotalAmount) != INPUT.LEND.coupon.useConditions.redeemAmtMaxLimit` |
| 计算券前券后金额 | 优惠券-计算优惠成份 决策流 | `ToDecimal(TEMP.originTotalAmount - TEMP.currentTotalAmount) == INPUT.LEND.coupon.useConditions.redeemAmtMaxLimit` |
| 获取当前分期原始数据 | 最后一期处理 | `TEMP.i == INNER.LEND_TRIAL.totalStage` |
| 获取当前分期原始数据 | 非最后一期处理 | `TEMP.i < INNER.LEND_TRIAL.totalStage` |
| 最后一期处理 | 只有保费处理 | `INPUT.LEND.coupon.useConditions.effectiveComponentList.Count() == 1  && INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE)` |
| 最后一期处理 | 优惠成份不只有保费 | `!(INPUT.LEND.coupon.useConditions.effectiveComponentList.Count() == 1  && INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE))  ` |
| 循环参数增加 | 获取当前分期原始数据 | `TEMP.i <= INNER.LEND_TRIAL.totalStage` |
| 循环参数增加 | 优惠券-计算优惠成份 决策流 | `TEMP.i > INNER.LEND_TRIAL.totalStage` |

## 节点详情

### 利率折扣券

- 类型: `RULE`，执行模式: `ALL`

**规则集: 前置处理** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 前置处理 | `无条件` | `TEMP.logRecords.Append("【开始处理优惠券"+INPUT.LEND.coupon.couponType+"】");<br/>TEMP.amountList.Clear();` |

### 试算原始数据备份

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 清空试算数据备份 | `TEMP.trialPlans.Count()>0` | `TEMP.trialPlans.Clear();` |
| 试算原始数据备份 | `from plan in OUTPUT.LEND.trialPlans` | `TEMP.trialPlans.Append(TEMP.trialPlans with{<br/>    principal = plan.principal,<br/>    interest = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    originalPrincipal = plan.originalPrincipal,<br/>    originalInterest = plan.originalInterest,<br/>    originalWarrantyFee = plan.originalWarrantyFee,<br/>    couponPrincipal = plan.couponPrincipal,<br/>    couponInterest = plan.couponInterest,<br/>    couponWarrantyFee = plan.couponWarrantyFee,<br/>    adjustPrincipal = plan.adjustPrincipal,<br/>    adjustInterest = plan.adjustInterest,<br/>    adjustWarrantyFee = plan.adjustWarrantyFee,<br/>    stageNo = plan.stageNo,<br/>    repaymentDate = plan.repaymentDate<br/>});` |

### 计算折后利率

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算折扣后利率 | `无条件` | `// 利率折扣<br/>TEMP.discount = ToDecimal(1 - INPUT.LEND.coupon.useConditions.discountRatioValue);<br/>// 折扣后利率<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = ToDecimal(TEMP.discount * INNER.LEND_TRIAL.calcAnnualFeeRate);` |
| 优惠券下限 | `INPUT.LEND.coupon.useConditions.discountRatioLimitValue > 0` | `INNER.LEND_TRIAL.calcAnnualFeeRate = <br/>Min(<br/>    Max(INNER.LEND_TRIAL.calcAnnualFeeRate,INPUT.LEND.coupon.useConditions.discountRatioLimitValue),<br/>    INNER.LEND_TRIAL.annualFeeRate<br/>);` |
| 折扣后利率低于资金成本使用资金成本计算 | `INPUT.LEND.fundConfigs.capitalIRR > 0 &&<br/>INPUT.LEND.fundConfigs.capitalIRR > INNER.LEND_TRIAL.calcAnnualFeeRate` | `INNER.LEND_TRIAL.calcAnnualFeeRate = INPUT.LEND.fundConfigs.capitalIRR;` |

### 借款分期计划计算 决策流

> 子决策流（包含 14 个节点），详见对应文档。

### 计算券前券后金额

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 初始化 | `无条件` | `TEMP.currentTotalAmount = 0;<br/>TEMP.originTotalAmount = 0;` |

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算券后金额 | `from plan in OUTPUT.LEND.trialPlans` | `TEMP.currentTotalAmount += plan.interest + plan.principal + plan.warrantyFee;` |
| 计算券前金额 | `from plan in TEMP.trialPlans` | `TEMP.originTotalAmount += plan.interest + plan.principal + plan.warrantyFee;` |
| 计算券前券后金额 | `无条件` | `TEMP.logRecords.Append("计算券前券后金额-券后总:"+TEMP.currentTotalAmount);<br/>TEMP.logRecords.Append("计算券前券后金额-券前总:"+TEMP.originTotalAmount);` |

### 反推IRR

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 反推IRR | `无条件` | `INNER.LEND_TRIAL.principal = INPUT.LEND.principal;<br/>TEMP.logRecords.Append("【优惠金额大于券面额，开始反算IRR】");` |

### 优惠券-折扣券折扣金额大于面额反推irr 决策流

> 子决策流（包含 7 个节点），详见对应文档。

### 设定利率

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 设定利率 | `无条件` | `INNER.LEND_TRIAL.calcAnnualFeeRate = Min(irr,INPUT.LEND.annualFeeRate);<br/>TEMP.logRecords.Append("【反算IRR："+irr+"，用户定价："+INPUT.LEND.annualFeeRate+"】");` |

### 借款分期计划计算 决策流

> 子决策流（包含 14 个节点），详见对应文档。

### 优惠券-计算优惠成份 决策流

> 子决策流（包含 6 个节点），详见对应文档。

### 计算券前券后金额

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 初始化 | `无条件` | `TEMP.currentTotalAmount = 0;<br/>TEMP.originTotalAmount = 0;` |

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算券后金额 | `from plan in OUTPUT.LEND.trialPlans` | `TEMP.currentTotalAmount += plan.interest + plan.principal + plan.warrantyFee;` |
| 计算券前金额 | `from plan in TEMP.trialPlans` | `TEMP.originTotalAmount += plan.interest + plan.principal + plan.warrantyFee;` |
| 计算券前券后金额 | `无条件` | `TEMP.logRecords.Append("计算券前券后金额-券后总:"+TEMP.currentTotalAmount);<br/>TEMP.logRecords.Append("计算券前券后金额-券前总:"+TEMP.originTotalAmount);` |

### 循环参数初始化

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 获取当前分期原始数据

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 获取当前分期原始数据 | `from plan in TEMP.trialPlans<br/>where plan.stageNo == TEMP.i` | `TEMP.iStageInterest = plan.originalInterest;<br/>TEMP.iStagePrincipal = plan.originalPrincipal;<br/>TEMP.iStageWarrantyFee = plan.originalWarrantyFee;<br/>TEMP.interest = plan.interest;<br/>TEMP.warrantyFee = plan.warrantyFee;<br/>TEMP.iStageAmount = plan.originalAmount;` |

### 最后一期处理

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 优惠成份只有保费 | `INPUT.LEND.coupon.useConditions.effectiveComponentList.Count() == 1 <br/>&& INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE)` | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i<br/>update plan.warrantyFee = TEMP.iStageWarrantyFee - TEMP.leftCouponAmount;` |
| 优惠成份不只有保费且券后也有保费 | `!(INPUT.LEND.coupon.useConditions.effectiveComponentList.Count() == 1 <br/>&& INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE)) ` | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i and plan.warrantyFee > 0<br/>update plan.warrantyFee = TEMP.iStageWarrantyFee - TEMP.leftCouponAmount;` |

### 只有保费处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 只有保费处理 | `TEMP.iStageWarrantyFee > 0` | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i<br/>update plan.warrantyFee = TEMP.warrantyFee - TEMP.leftCouponAmount` |

### 循环参数增加

- 类型: `SCRIPT`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 优惠成份不只有保费

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 保费处理 | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i && plan.warrantyFee > 0` | `TEMP.couponWarrantyFee = Min(TEMP.leftCouponAmount,TEMP.warrantyFee);<br/>plan.warrantyFee = TEMP.warrantyFee - TEMP.couponWarrantyFee;<br/>TEMP.leftCouponAmount -= TEMP.couponWarrantyFee;` |
| 利息处理 | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i` | `plan.interest = TEMP.interest - Min(plan.interest,TEMP.leftCouponAmount);` |

### 非最后一期处理

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 非最后一期处理 | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i` | `TEMP.leftCouponAmount -= TEMP.interest - plan.interest <br/>+ TEMP.warrantyFee - plan.warrantyFee;` |

### 优惠券-反推IRR 决策流

> 子决策流（包含 6 个节点），详见对应文档。
