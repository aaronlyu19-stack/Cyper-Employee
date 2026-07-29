# 利息优惠券 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 10

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["利息优惠券"]
    N2[/"循环期数初始化"\]
    N3{"是否是优惠期数"}
    N4["获取优惠方式"]
    N5["计算费用直减金额"]
    N6["计算优惠金额并赋值"]
    N7[/"循环参数增加"\]
    N8["计算息费折扣金额"]
    N9["跳过处理"]
    N0 --> N1
    N1 --> N2
    N2 --> N3
    N3 -->|"( i <= INPUT.LEND.coupon.useConditions.o..."| N4
    N3 -->|"!( ( i <= INPUT.LEND.coupon.useCondition..."| N9
    N4 -->|"INPUT.LEND.coupon.useConditions.offerTyp..."| N5
    N5 --> N6
    N6 --> N7
    N7 -->|"i <= INNER.LEND_TRIAL.totalStage"| N3
    N4 -->|"INPUT.LEND.coupon.useConditions.offerTyp..."| N8
    N8 --> N6
    N9 --> N7
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 是否是优惠期数 | 获取优惠方式 | `( i <= INPUT.LEND.coupon.useConditions.offerPeriods      && INPUT.LEND.coupon.useConditions.offerPeriodsType == "FRONT" ) \|\| ( INNER.LEND_TRIAL.totalStage - i < INPUT.LEND.coupon.useConditions.offerPeriods     && INPUT.LEND.coupon.useConditions.offerPeriodsType == "BACK" )` |
| 是否是优惠期数 | 跳过处理 | `!(     (     i <= INPUT.LEND.coupon.useConditions.offerPeriods          && INPUT.LEND.coupon.useConditions.offerPeriodsType == "FRONT"     ) \|\| (     INNER.LEND_TRIAL.totalStage - i < INPUT.LEND.coupon.useConditions.offerPeriods         && INPUT.LEND.coupon.useConditions.offerPeriodsType == "BACK"     ) )` |
| 获取优惠方式 | 计算费用直减金额 | `INPUT.LEND.coupon.useConditions.offerType == "RATECUT"` |
| 循环参数增加 | 是否是优惠期数 | `i <= INNER.LEND_TRIAL.totalStage` |
| 获取优惠方式 | 计算息费折扣金额 | `INPUT.LEND.coupon.useConditions.offerType == "RATEOUT"` |

## 节点详情

### 利息优惠券

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 利息优惠券 | `无条件` | `TEMP.logRecords.Append("【开始处理优惠券"+INPUT.LEND.coupon.couponType+"】");` |

### 循环期数初始化

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 是否是优惠期数

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 是否是优惠期数 | `无条件` | `tempIntegers.Append(i);` |

### 获取优惠方式

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_

### 计算费用直减金额

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算费用直减金额 | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i` | `iStageInterest = plan.interest;<br/>iStageWarrantyFee = plan.warrantyFee;<br/>// 减免总金额<br/>tempInteger = Min(iStageInterest + iStageWarrantyFee,yuanToFen(INPUT.LEND.coupon.value));<br/><br/>TEMP.logRecords.Append("息费券每期减免金额："+tempInteger);` |

### 计算优惠金额并赋值

- 类型: `RULE`，执行模式: `ALL`

**规则集: 获取优惠券抵扣** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 抵扣保费 | `INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE) && tempInteger > 0` | `// 优惠券剩余金额，小于0取0<br/>TEMP.leftCouponAmount = Max(tempInteger - iStageWarrantyFee,0);<br/><br/>// 优惠后保费值，小于0取0<br/>iStageWarrantyFee = Max(iStageWarrantyFee - tempInteger,0);<br/><br/>tempInteger = TEMP.leftCouponAmount;` |
| 抵扣利息 | `INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_FEE) && tempInteger > 0` | `// 优惠后利息值 小于0取0<br/>iStageInterest = Max(iStageInterest - tempInteger,0);` |

**规则集: 抵扣金额赋值** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 抵扣金额赋值 | `from d in OUTPUT.LEND.trialPlans<br/>where d.stageNo == i` | `d.interest = iStageInterest;<br/>d.couponInterest = d.originalInterest - d.interest;<br/>d.warrantyFee = iStageWarrantyFee;<br/>d.couponWarrantyFee = d.originalWarrantyFee - d.warrantyFee` |

### 循环参数增加

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 计算息费折扣金额

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算息费折扣金额 | `from plan in OUTPUT.LEND.trialPlans<br/>where plan.stageNo == TEMP.i` | `iStageInterest = plan.interest;<br/>iStageWarrantyFee = plan.warrantyFee;<br/>// 减免总金额<br/>TEMP.roundSupport = (iStageInterest + iStageWarrantyFee) * INPUT.LEND.coupon.useConditions.discountRatioValue;<br/>tempInteger = Min(roundHalfUp(TEMP.roundSupport,0),INPUT.LEND.coupon.useConditions.redeemAmtMaxLimit);<br/>TEMP.logRecords.Append("息费券每期折扣金额："+tempInteger);` |

### 跳过处理

- 类型: `RULE`，执行模式: `ALL`

_(无规则配置)_
