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
| **接口响应时间** | 待补充 | APM 监控 | 告警 |
| **数据库查询** | 待补充 | 慢查询日志 | 优化索引 |
| **消息堆积** | 待补充 | MQ 监控 | 扩容消费者 |

### 容量约束

| 资源 | 限制 | 说明 |
|------|------|------|
| **数据库连接池** | maxActive=10 | 每个数据源独立连接池 |
| **bizflow 线程池** | maxPoolSize=200, queueCapacity=1000 | BizFlow 流程执行 |
| **taskExecutor** | maxPoolSize=100, queueCapacity=20000 | 通用异步任务 |
| **commonExecutor** | maxPoolSize=20, queueCapacity=2000 | 通用并发查询 |
| **aresDeductExecutor** | maxPoolSize=15, queueCapacity=2000 | Ares 端扣款 |
| **manualDeductExecutor** | maxPoolSize=15, queueCapacity=2000 | 人工扣款 |
| **manualDeductBatchExecutor** | maxPoolSize=15, queueCapacity=2000 | 批量人工扣款 |

### 技术限制

| 限制项 | 说明 | 影响 | 解决方案 |
|--------|------|------|---------|
| **Java 8** | 运行时版本固定 | 无法使用高版本特性 | 部门统一升级计划 |
| **Feign 不重试** | Retryer.NEVER_RETRY | 调用失败不自动重试 | 业务层重试（扣款/退款等不可重试场景） |
| **单库无分表** | 所有业务表在单库 | 大表查询可能变慢 | 按需评估分表或归档 |

---

## 业务约束

### 业务规则

| 规则编号 | 规则描述 | 约束类型 | 配置项 |
|---------|---------|---------|--------|
| BR-001 | 每张卡最大扣款数量限制 | 硬约束 | manual_deduct_config.cardMaxDeductNum |
| BR-002 | 不支持的渠道不允许扣款 | 硬约束 | manual_deduct_config.unSupportChannel |
| BR-003 | 批量扣款单次最大条数 | 硬约束 | manual_deduct_config.batchManualMaxSizePerTime |
| BR-004 | 退款金额必须等于溢缴款金额 | 硬约束 | 代码校验 |
| BR-005 | 调增总金额 ≤ 调减总金额 | 硬约束 | 代码校验 |
| BR-006 | 单笔调账金额 ≤ 剩余金额 | 硬约束 | 代码校验 |
| BR-007 | 银行流水号不可重复 | 硬约束 | 代码校验 |
| BR-008 | 挂账交易金额必须为正数 | 硬约束 | 代码校验 |
| BR-009 | 转账日期 ≤ 查询银行流水最大间隔（30天） | 硬约束 | charge_up_config.queryBankMaxIntervalDays |
| BR-010 | 预约订单数量 ≤ 30 | 硬约束 | repay_reserve_config.submitOrderNumber |
| BR-011 | 不支持提前结清订单的部分还款 | 硬约束 | 代码校验 |
| BR-012 | 不允许订单制与账单制混合打包还款 | 硬约束 | 代码校验 |
| BR-013 | 对账 Excel 行数 ≤ 10000 | 硬约束 | reconciliation_excel_max_size |
| BR-014 | 网银转账日期必须等于对账业务日期 | 硬约束 | 代码校验 |
| BR-015 | 退款试算限制（5100笔，分区50） | 硬约束 | refund_trial_limit |
| BR-016 | 预约过期时间60分钟 | 软约束 | repay_reserve_config.expireMinutes |
| BR-017 | 不准调账的银行名单 | 硬约束 | not_allow_adjust_banks |

### 数据约束

> 通用数据校验规则（手机号、身份证、银行卡格式等）见 [数据库规范](standards/database.md)。以下仅列出本系统特有的数据约束。

| 字段 | 约束 | 校验位置 | 错误提示 |
|------|------|---------|---------|
| 退款单号 | 全局唯一 | RefundService | 退款单号重复 |
| 工单号 | 全局唯一 + 分布式锁 | AccountAdjustService | 工单已存在 |
| 银行流水号 | 挂账表内唯一 | ChargeUpService | 银行流水号已存在 |
| 预约编号 | 全局唯一 | OfflineRepayService | 预约编号重复 |
| 对账编号 | 全局唯一 | ReconciliationService | 对账编号重复 |

### 时间约束

| 场景 | 时间限制 | 超时处理 |
|------|---------|---------|
| **预约过期** | 60 分钟 | 定时任务自动过期 |
| **BPM 审批** | 按 BPM 配置 | 超时标记 EXPIRED |
| **退款支付** | 按支付通道配置 | 定时查询支付结果 |

---

## 合规要求

### 数据安全

| 要求 | 实现方式 | 检查方式 |
|------|---------|---------|
| **日志脱敏** | 身份证、卡号、手机号脱敏 | 代码审查 |
| **数据访问控制** | 操作人/操作部门记录 | 审计日志 |
| **Vault 凭证** | 数据库密码通过 Vault 管理 | 配置审计 |

**敏感字段脱敏**（退款、挂账等场景）：
- 手机号：`138****1234`
- 身份证号：`110101********1234`
- 银行卡号：`6222 **** **** 1234`

### 审计要求

| 审计项 | 记录内容 | 保留期限 |
|--------|---------|---------|
| **对账操作日志** | reconciliation_operation_log 表 | 永久 |
| **挂账修改日志** | t_charge_up_update_log 表 | 永久 |
| **调账交易日志** | account_adjust_trans_log 表 | 永久 |
| **退款补偿日志** | refund_compensation_order_log 表 | 永久 |
| **调账配置操作日志** | adjust_config_operation_log 表 | 永久 |

### 监管要求

没有。本系统为运营后台，不直接面向终端用户，无额外监管要求。

---

## 依赖约束

### 上游系统约束

| 上游系统 | 约束 | 影响 | 应对策略 |
|---------|------|------|---------|
| **loancore** | 锁单/预约保存必须成功 | 预约线下还款失败 | 错误码提示重试 |
| **feecalculator** | 调账试算依赖 | 调账无法计算 | 提示系统异常 |
| **paymentengine** | 支付执行 + 银行卡查询 | 退款支付失败 | 定时查询支付结果 |
| **flowplus (BPM)** | 审批流程发起/回调 | 工单无法审批 | MQ 回调补偿 |
| **repayfront** | 还款前置校验 | 预约校验失败 | 可通过开关跳过（isRepayFrontCheck） |

### 下游系统约束

没有。本系统不作为其他系统的上游强依赖。Feign 接口供下游调用但非关键链路。

---

## 环境约束

> 部门统一的环境配置、发布流程见 [环境配置](architecture/environments.md)。以下仅列出本系统特有的环境约束。

| 环境 | 约束 | 说明 |
|------|------|------|
| 多数据源 | bigprd 只读 | 大数据库不允许写操作 |
| Redis | 3 节点 ElastiCache | 分布式锁依赖 |
| RabbitMQ | cluster3 集群 | BPM 回调等核心消息 |

---

## 变更约束

### 接口变更

> 通用接口变更规则见 [API 规范](standards/api.md)。以下仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 通知方式 |
|---------|------|---------|
| Feign 接口变更 | 需通知所有下游调用方 | 联合评审 |
| MQ Exchange/Queue 变更 | 需通知生产者/消费者双方 | 联合评审 |

### 数据库变更

> 通用 DDL 变更规则见 [数据库规范](standards/database.md)。以下仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 审批流程 |
|---------|------|---------|
| 主库表结构变更 | 需评估 3 个数据源影响 | DBA 审批 |
| bigprd 库变更 | 只读库由大数据团队管理 | 大数据团队审批 |

---

## 相关文档

- [系统概览](overview.md) - SLA 承诺
- [技术架构](technical-architecture.md) - 技术选型
- [编码基线](coding-baseline.md) - 代码规范