# 交易满减券 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 4

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["交易满减券"]
    N2["计算减免后的本金"]
    N3[["借款分期计划计算 决策流"]]
    N0 --> N1
    N1 --> N2
    N2 --> N3
```

## 节点详情

### 交易满减券

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 交易满减券 | `无条件` | `TEMP.logRecords.Append("【开始处理优惠券"+INPUT.LEND.coupon.couponType+"】");` |

### 计算减免后的本金

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算减免后的本金 | `无条件` | `INNER.LEND_TRIAL.principal = Max(ToInteger(INPUT.LEND.principal - INPUT.LEND.coupon.useConditions.fenToYuanValue * 100),0);` |

### 借款分期计划计算 决策流

> 子决策流（包含 14 个节点），详见对应文档。
