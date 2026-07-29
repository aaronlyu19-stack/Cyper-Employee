# 技术与业务约束

> **维度 2.6**：技术限制、业务规则、合规要求
>
> **本文档职责**：记录"系统的红线和限制"——性能约束、容量约束、状态机约束、外部依赖约束、已知技术债
>
> **不在本文档范围**：编码规范 → `coding-baseline.md`；表结构 → `data-relationships.md`；架构设计 → `technical-architecture.md`

---

## 技术约束

### 性能约束

| 指标 | 约束值 | 监控方式 | 超标处理 |
|------|--------|---------|---------|
| **扣款单批量查询超时** | 8000ms（`query_deduct_bill_wait_milliseconds`，AppConf） | 超时异常 | 超时后返回已完成部分 |
| **MQ 消费并发** | concurrency=3, prefetch=5 | MQ 监控 | 调整并发参数 |

### 容量约束

| 资源 | 限制 | 配置来源 | 说明 |
|------|------|---------|------|
| **扣款单批量查询数量** | 最大 200 条 | `query_deduct_bill_by_repay_apply_no_limit_size`（AppConf，prod=200） | 超过抛出参数超限异常 |
| **退款小时限额** | 默认 1000000 分（10000 元） | `estimated_total_refund_amt_cent_pper_hour`（AppConf） | Redis 小时计数器控制 |

### 技术限制

| 限制项 | 说明 | 影响 | 解决方案 |
|--------|------|------|---------|
| **MySQL 热数据膨胀** | 还款单据持续增长 | 查询变慢 | HBase 归档冷热分离（RepayDataArchJob） |
| **乐观锁字段命名** | 部分实体使用 `edtion`（拼写错误），部分使用 `edition` | 不统一 | 历史遗留，新代码使用 edition |

---

## 业务约束

### 业务规则

| 规则编号 | 规则描述 | 约束类型 | 违反后果 |
|---------|---------|---------|---------|
| BR-001 | 同一 bizSerial 不可重复提交还款申请 | 硬约束 | 返回已有申请结果 |
| BR-002 | 分期制与账期制不允许混合还款 | 硬约束 | 拒绝申请（ErrorCode 5012） |
| BR-003 | 灵活还款仅支持单笔订单 | 硬约束 | 拒绝申请（ErrorCode 5011） |
| BR-004 | 还款请求金额必须与实际应还金额一致 | 硬约束 | 拒绝申请（ErrorCode 5014） |
| BR-005 | 分期计划在还款中状态时不可重复提交 | 硬约束 | 拒绝申请（ErrorCode 5012） |
| BR-006 | 退款金额不可超过本金 + 利息之和 | 硬约束 | 退款校验失败 |
| BR-007 | 提前结清退款需订单已结清且经过至少 1 天 | 硬约束 | 跳过不处理 |

### 配置开关（@AppConf）

| 配置项 | 类型 | 生产值 | 说明 |
|--------|------|--------|------|
| repayengine_query_from_slave_switch | BOOLEAN | true | 控制查询是否走从库 |
| repayengine_gray_api_conf | MAP | - | 灰度路由配置，控制 BizFlow 版本 |
| repayengine_hbase_query_config | MAP | - | HBase 查询开关和灰度用户 |
| repayengine_repay_trial_v3_white_assetId_list | LIST | - | V3 试算白名单资方 ID |
| repayengine_rebate_bill_config | OBJECT | - | 返现配置 |
| repayengine_refund_time | STRING | 10,16 | 退款时间窗口（小时） |
| estimated_total_refund_amt_cent_pper_hour | LONG | 1000000 | 每小时退款金额上限（分） |
| repayengine_black_white_roster | MAP | - | 退款黑白名单 |
| repayengine_refund_to_loan_switch | BOOLEAN | - | 退款到贷中开关 |
| query_deduct_bill_by_repay_apply_no_limit_size | INTEGER | 200 | 批量查询扣款单数量上限 |
| query_deduct_bill_wait_milliseconds | LONG | 8000 | 并发查询等待超时（毫秒） |

### 数据约束

> 通用数据校验规则（手机号、身份证、银行卡格式等）见 [数据库规范](standards/database.md)。以下仅列出本系统特有的数据约束。

| 字段 | 约束 | 校验位置 | 错误提示 |
|------|------|---------|---------|
| orderParam（查询参数） | 不允许包含特殊字符（防注入） | 查询接口入口 | 抛出异常 |

### 时间约束

| 场景 | 时间限制 | 超时处理 |
|------|---------|---------|
| **退款时间窗口** | 默认 10:00-16:00（`repayengine_refund_time` 配置） | 不在窗口内则跳过 |
| **退款小时配额** | 除最后一小时外，当前小时累计退款不超过配额 | 超额后跳过 |
| **返现事件延迟** | 创建时间 - `rebateEventBeforeDurationTime`（默认 1 秒） | 延迟后再处理 |

---

## 合规要求

### 数据安全

| 要求 | 实现方式 | 检查方式 |
|------|---------|---------|
| **敏感数据加密** | CryptoUtils 工具类（repayengine-util 模块） | 代码审查 |

### 审计要求

没有。

### 监管要求

没有。

---

## 依赖约束

### 上游系统约束

| 上游系统 | 约束 | 影响 | 应对策略 |
|---------|------|------|---------|
| **loancore（贷款核心）** | 入账接口调用 | 入账失败导致扣款单 RECORD_FAILED | 异步重试 |
| **feecalculator（算费）** | V1/V2/V3 三版本并存 | 需按灰度配置路由 | 灰度路由 + 多版本 Client |
| **payment（支付系统）** | 扣款结果异步 MQ 回调 | 扣款状态依赖 MQ 消息 | 超时查询补偿 |
| **coupon（优惠券）** | 优惠券锁定/核销 | 锁定失败影响优惠还款 | 降级不使用优惠券 |

### 下游系统约束

| 下游系统 | 约束 | 影响 | 应对策略 |
|---------|------|------|---------|
| **autodeduct（自动扣款）** | 消费还款结果 MQ 消息 | 消息延迟影响自动扣款调度 | MQ 可靠投递 |
| **loanproduct** | 消费还款结果 MQ 消息 | 消息丢失影响产品状态 | MQ 可靠投递 |

---

## 环境约束

> 部门统一的环境配置、发布流程见 [环境配置](architecture/environments.md)。以下仅列出本系统特有的环境约束。

| 环境 | 约束 | 说明 |
|------|------|------|
| MQ 消费 | 通过配置开关控制 | `consumer.mq.recharge=true` 和 `consumer.mq.deduct.result=true` 控制是否启用 MQ 消费 |

---

## 变更约束

### 接口变更

> 通用接口变更规则见 [API 规范](standards/api.md)。以下仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 通知方式 |
|---------|------|---------|
| BizFlow 流程版本变更 | 需通过灰度路由配置（`repayengine_gray_api_conf`）灰度发布 | 配置变更 |
| 算费版本切换 | FeecalculatorClient V1/V2/V3 需要灰度切换 | 配置变更 |

### 数据库变更

> 通用 DDL 变更规则见 [数据库规范](standards/database.md)。以下仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 审批流程 |
|---------|------|---------|
| 新增表 | 需同步到 4 个数据源的对应 Mapper 包 | 常规审批 |

---

## 相关文档

- [系统概览](overview.md) - SLA 承诺
- [技术架构](technical-architecture.md) - 技术选型
- [编码基线](coding-baseline.md) - 代码规范