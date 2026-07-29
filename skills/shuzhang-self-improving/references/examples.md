# 条目示例

数账场景下各类条目的完整示例，供参考格式。

## Learning: 同事纠正（correction）

```markdown
## [LRN-20260424-001] correction

**Logged**: 2026-04-24T10:30:00Z
**Priority**: high
**Status**: pending
**Area**: repayment

### Summary
提前还款违约金计算基数理解错误

### Details
我之前认为提前还款违约金的计算基数包含已计提未收利息。
同事确认不含——基数仅为剩余本金。
代码中 RepayCalcService.java:L152 逻辑与此一致。

### Suggested Action
更新对提前还款违约金的理解：违约金 = 剩余本金 × 费率，不含已计提未收利息。
提升到 memory/decisions/ 作为已确认的业务规则。

### Metadata
- Source: user_feedback
- Related Files: repayment-service/src/main/java/com/shuhe/repay/service/RepayCalcService.java:L152
- Tags: repayment, prepayment, penalty, money-rule
- See Also:

---
```

## Learning: 知识缺口（knowledge_gap），已提升

```markdown
## [LRN-20260424-002] knowledge_gap

**Logged**: 2026-04-24T14:22:00Z
**Priority**: high
**Status**: promoted
**Promoted-To**: memory/systems/repayment-service.md
**Promoted-At**: 2026-04-24T16:00:00Z
**Area**: cross-system

### Summary
提前还款接口调支付失败时不回滚本地状态

### Details
还款服务的提前还款接口 POST /repay/prepay 调用支付服务 PaymentService.deduct，
失败时会抛 PaymentException 但不回滚本地还款状态。
调用方需自行实现补偿逻辑。来源：RepaymentServiceImpl.java:L287

### Suggested Action
在 memory/systems/repayment-service.md 的"已知注意事项"中记录此行为。
涉及提前还款的方案评审时，必须确认调用方的补偿策略。

### Metadata
- Source: code_discovery
- Related Files: repayment-service/src/main/java/com/shuhe/repay/service/impl/RepaymentServiceImpl.java:L287
- Tags: repayment, payment, cross-system, fund-risk

---
```

## Learning: 最佳实践（best_practice），提升到 memory/lessons/

```markdown
## [LRN-20260424-003] best_practice

**Logged**: 2026-04-24T16:00:00Z
**Priority**: high
**Status**: promoted
**Promoted-To**: memory/lessons/cross-system-enum-change.md
**Promoted-At**: 2026-04-25T10:00:00Z
**Area**: cross-system

### Summary
跨服务枚举值变更前必须全仓库 grep 引用方

### Details
改还款服务的状态枚举 RepayStatus 从 PAID 改名为 SETTLED，
上线后客户中心 BillDisplayService 硬编码匹配 PAID，账单状态展示异常。
根因：没有通知下游消费方。

### Suggested Action
修改任何跨服务共享的枚举/状态码/科目编码前，必须：
1. 全仓库组 grep 该值的所有引用
2. 所有消费方同步改动
3. 必要时用兼容期（新旧值并存）

### Metadata
- Source: conversation
- Related Files: repayment-service/RepayStatus.java, customer-center/BillDisplayService.java
- Tags: cross-system, enum, breaking-change
- Pattern-Key: cross-system.shared_enum_change
- Recurrence-Count: 1
- First-Seen: 2026-04-24
- Last-Seen: 2026-04-24

---
```

## Error: 工具调用失败

```markdown
## [ERR-20260424-A3F] sls_log_query

**Logged**: 2026-04-24T09:15:00Z
**Priority**: medium
**Status**: resolved
**Area**: tools

### Summary
SLS 查询还款服务日志超时

### Error
```
TimeoutError: SLS query timed out after 30000ms
Query: service:repayment-service AND level:ERROR | select count(*) as cnt
```

### Context
- 命令：通过 sls-log-query 技能查询还款服务最近 24 小时的 ERROR 日志
- 时间范围：24h，数据量大导致超时
- 环境：生产环境 SLS

### Suggested Fix
缩小查询时间范围到 1-2 小时，或添加更精确的过滤条件减少扫描量。

### Metadata
- Reproducible: yes（查询范围大于 12h 时容易复现）
- Related Files: 无
- See Also:

### Resolution
- **Resolved**: 2026-04-24T09:25:00Z
- **Commit/PR**: 无代码变更
- **Notes**: 将 SLS 查询范围限制在 6 小时内，需要更长范围时分段查询

---
```

## Feature Request: 同事要求的能力

```markdown
## [FEAT-20260424-001] reconciliation_diff_analysis

**Logged**: 2026-04-24T16:45:00Z
**Priority**: high
**Status**: pending
**Area**: cross-system

### Requested Capability
自动分析还款-支付对账差异，找出差异原因

### User Context
运营同事每天要人工核对还款和支付的对账差异表，识别差异原因（超时单、重复扣款、状态不一致等）。
希望数账能自动拿对账差异数据，按差异类型分类并给出处理建议。

### Complexity Estimate
complex

### Suggested Implementation
1. 从 DP 拉取对账差异明细
2. 基于差异特征（金额差、状态差、时间差）自动分类
3. 按类型输出处理建议模板
需要对接 DP 数据平台 + 了解对账差异的业务分类规则

### Metadata
- Frequency: recurring（每天都有人工对账需求）
- Related Features: SLS 日志查询、DP 数据查询

---
```

## Learning: 提升到 SOUL.md

```markdown
## [LRN-20260425-001] best_practice

**Logged**: 2026-04-25T09:00:00Z
**Priority**: high
**Status**: promoted
**Promoted-To**: SOUL.md
**Promoted-At**: 2026-04-28T10:00:00Z
**Area**: process

### Summary
方案评审前必须画跨系统调用链路图

### Details
连续三次方案评审中，发现跨系统影响被遗漏，原因都是评审时只看了单系统设计文档，
没有画全链路调用图。画了之后遗漏率显著下降。

### Suggested Action
在 SOUL.md 的"工作方式 - 技术方案评审时"中加入：
"涉及多系统的方案，评审前必须画出跨系统调用链路图。"

### Metadata
- Source: conversation
- Related Files: SOUL.md
- Tags: process, review, cross-system
- Pattern-Key: process.cross_system_review_diagram
- Recurrence-Count: 3
- First-Seen: 2026-04-20
- Last-Seen: 2026-04-25

---
```

## Learning: 抽取为技能

```markdown
## [LRN-20260428-001] best_practice

**Logged**: 2026-04-28T11:00:00Z
**Priority**: high
**Status**: promoted_to_skill
**Skill-Path**: skills/cross-system-enum-check
**Area**: cross-system

### Summary
跨服务共享枚举/状态码/编码变更的安全检查流程

### Details
多次出现修改共享枚举后遗漏消费方的问题。总结出一套标准检查流程，
适用于所有类型的跨服务共享值变更（枚举、状态码、科目编码、消息字段名、错误码）。

### Suggested Action
已抽取为独立技能 skills/cross-system-enum-check，可复用。

### Metadata
- Source: conversation
- Related Files: 多个服务的共享枚举类
- Tags: cross-system, enum, breaking-change, safety-check
- See Also: LRN-20260424-003, ERR-20260426-B2C

---
```
