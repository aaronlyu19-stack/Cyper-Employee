# 首期息费减免券 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 5

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["获取首期金额"]
    N2{"获取优惠券金额"}
    N3["抵扣保费赋值"]
    N4["抵扣利息赋值"]
    N0 --> N1
    N1 --> N2
    N2 -->|"INPUT.LEND.fundConfigs.containWarrantyFe..."| N3
    N2 -->|"!( INPUT.LEND.fundConfigs.containWarrant..."| N4
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 获取优惠券金额 | 抵扣保费赋值 | `INPUT.LEND.fundConfigs.containWarrantyFee && INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE)` |
| 获取优惠券金额 | 抵扣利息赋值 | `!( INPUT.LEND.fundConfigs.containWarrantyFee && INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE) )` |

## 节点详情

### 获取首期金额

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 获取首期金额 | `from d in OUTPUT.LEND.trialPlans<br/>where d.stageNo == 1` | `TEMP.logRecords.Append("【开始处理优惠券"+INPUT.LEND.coupon.couponType+"】");<br/>// 获取第一期金额<br/>iStageInterest = d.interest;<br/>iStageWarrantyFee = d.warrantyFee;<br/>i = 1;` |

### 获取优惠券金额

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 获取优惠券金额 | `无条件` | `// 优惠券金额<br/>tempInteger = INPUT.LEND.coupon.value * 100;` |

### 抵扣保费赋值

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 抵扣保费赋值 | `from d in OUTPUT.LEND.trialPlans<br/>where d.stageNo == 1` | `// 优惠后保费值，小于0取0<br/>iStageWarrantyFee = Max(iStageWarrantyFee - tempInteger,0);<br/>// 保费赋值<br/>d.warrantyFee = iStageWarrantyFee;<br/>d.couponWarrantyFee = d.originalWarrantyFee - d.warrantyFee` |

### 抵扣利息赋值

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 抵扣利息赋值 | `from d in OUTPUT.LEND.trialPlans<br/>where d.stageNo == 1` | `// 优惠后利息值 小于0取0<br/>iStageInterest = Max(iStageInterest - tempInteger,0);<br/>// 利息赋值<br/>d.interest = iStageInterest;<br/>d.couponInterest = d.originalInterest - d.interest;` |
