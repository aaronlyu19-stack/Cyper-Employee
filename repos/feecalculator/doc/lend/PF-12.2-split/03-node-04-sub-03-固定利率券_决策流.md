# 固定利率券 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 7

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["固定利率券"]
    N2{"试算原始数据备份"}
    N3["计算固定利率"]
    N4[["借款分期计划计算 决策流"]]
    N5[["优惠券-计算优惠成份 决策流"]]
    N6[["优惠券-反推IRR 决策流"]]
    N0 --> N1
    N1 --> N2
    N2 -->|"!(INPUT.LEND.fundConfigs.rechargeType ==..."| N3
    N2 -->|"INPUT.LEND.fundConfigs.rechargeType == C..."| N6
    N3 --> N4
    N4 --> N5
    N6 --> N5
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 试算原始数据备份 | 计算固定利率 | `!(INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.bankStagePlans.Count() > 0)` |
| 试算原始数据备份 | 优惠券-反推IRR 决策流 | `INPUT.LEND.fundConfigs.rechargeType == CONSTANTS.LEND.rechargeTypeEnum.ALL_RECHARGE && INPUT.LEND.bankStagePlans.Count() > 0` |

## 节点详情

### 固定利率券

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 固定利率券 | `无条件` | `TEMP.logRecords.Append("【开始处理优惠券"+INPUT.LEND.coupon.couponType+"】");` |

### 试算原始数据备份

- 类型: `RULE`，执行模式: `EXCLUSIVE`

| 规则 | 条件 | 动作 |
|------|------|------|
| 清空试算数据备份 | `TEMP.trialPlans.Count() > 0` | `TEMP.trialPlans.Clear();` |
| 试算数据备份 | `from plan in OUTPUT.LEND.trialPlans` | `TEMP.trialPlans.Append(TEMP.trialPlans with{<br/>    principal = plan.principal,<br/>    interest = plan.interest,<br/>    warrantyFee = plan.warrantyFee,<br/>    originalPrincipal = plan.originalPrincipal,<br/>    originalInterest = plan.originalInterest,<br/>    originalWarrantyFee = plan.originalWarrantyFee,<br/>    couponPrincipal = plan.couponPrincipal,<br/>    couponInterest = plan.couponInterest,<br/>    couponWarrantyFee = plan.couponWarrantyFee,<br/>    adjustPrincipal = plan.adjustPrincipal,<br/>    adjustInterest = plan.adjustInterest,<br/>    adjustWarrantyFee = plan.adjustWarrantyFee,<br/>    stageNo = plan.stageNo,<br/>    repaymentDate = plan.repaymentDate<br/>});` |

### 计算固定利率

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算固定利率 | `无条件` | `INNER.LEND_TRIAL.calcAnnualFeeRate = INPUT.LEND.coupon.useConditions.fixedRate;` |
| 折扣后利率低于资金成本使用资金成本计算 | `INPUT.LEND.fundConfigs.capitalIRR > 0 &&<br/>INPUT.LEND.fundConfigs.capitalIRR > INNER.LEND_TRIAL.calcAnnualFeeRate;` | `INNER.LEND_TRIAL.calcAnnualFeeRate = INPUT.LEND.fundConfigs.capitalIRR;` |

### 借款分期计划计算 决策流

> 子决策流（包含 14 个节点），详见对应文档。

### 优惠券-计算优惠成份 决策流

> 子决策流（包含 6 个节点），详见对应文档。

### 优惠券-反推IRR 决策流

> 子决策流（包含 6 个节点），详见对应文档。
