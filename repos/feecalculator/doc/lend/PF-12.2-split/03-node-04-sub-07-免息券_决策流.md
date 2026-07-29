# 免息券 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 4

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["获取第一分期"]
    N2["计算优惠金额"]
    N3["首期赋值"]
    N0 --> N1
    N1 --> N2
    N2 --> N3
```

## 节点详情

### 获取第一分期

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 获取第一分期 | `from d in OUTPUT.LEND.trialPlans<br/>where d.stageNo == 1` | `TEMP.logRecords.Append("【开始处理优惠券"+INPUT.LEND.coupon.couponType+"】");<br/><br/>// 获取第一期金额<br/>iStageInterest = d.interest;<br/>iStageWarrantyFee = d.warrantyFee;<br/>iRepaymentDate = d.repaymentDate;<br/>i = 1;<br/><br/>// 首期实际计息天数<br/>calcFeeDays = getDiffDays(INNER.LEND_TRIAL.lendDate,iRepaymentDate);` |

### 计算优惠金额

- 类型: `RULE`，执行模式: `ALL`

**规则集: 计算优惠保费** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 计算优惠保费 | `INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_WARRANTY_FEE)` | `// 保费减免值<br/>tempInteger = Min(iStageWarrantyFee,roundHalfUp(1.0 * iStageWarrantyFee * INPUT.LEND.coupon.useConditions.freeDays / calcFeeDays,0));<br/>// 减免后保费<br/>iStageWarrantyFee = iStageWarrantyFee - tempInteger;<br/>` |
| 计算优惠利息 | `INPUT.LEND.coupon.useConditions.effectiveComponentList.Contains(CONSTANTS.COMPONENT_FEE)` | `// 利息减免值<br/>tempInteger = Min(iStageInterest,roundHalfUp(1.0*iStageInterest * INPUT.LEND.coupon.useConditions.freeDays / calcFeeDays,0));<br/>// 减免后利息<br/>iStageInterest = iStageInterest - tempInteger;` |

### 首期赋值

- 类型: `RULE`，执行模式: `ALL`

| 规则 | 条件 | 动作 |
|------|------|------|
| 首期赋值 | `from d in OUTPUT.LEND.trialPlans<br/>where d.stageNo == 1` | `d.interest = iStageInterest;<br/>d.couponInterest = d.originalInterest - d.interest;<br/>d.warrantyFee = iStageWarrantyFee;<br/>d.couponWarrantyFee = d.originalWarrantyFee - d.warrantyFee` |
