# 技术与业务约束

> **维度 2.6**：性能/容量约束、系统级业务规则、上游系统约束与降级策略、DDL 变更规则、技术债
>
> **本文档职责**：描述"系统受哪些限制"——仅记录 loancore 特有的约束，通用规则引用部门规范
>
> **不在本文档范围**：编码规范 → `coding-baseline.md`；表结构 → `data-relationships.md`

---

## 性能约束

| 指标 | 约束值 | 说明 |
|------|--------|------|
| **Feign 调用超时** | 读/连接各 10s | 全局 Ribbon 配置，无按服务覆盖 |
| **分布式锁（DDD 层）** | 等待 3s / 持有 120s | cls-base `@DistLock` |
| **分布式锁（组件层）** | 等待 15s / 持有 30s | loancore-component `@DistLock` |
| **Redis 缓存 TTL** | 系统状态 23 小时 | `SystemCacheGrayConfig.timeout` |
| **批量 chunk 大小** | 台账 200 条/chunk | `ledgerCommitInterval`，其他可配 |
| **批量 Job 挂起检测** | 1 小时 | `batchJobFixTimeoutMillis` |
| **Dataphin 网关超时** | 连接/读各 5 分钟 | 内部轮询无真实超时（硬编码大值） |

---

## 容量约束

| 资源 | 限制 | 说明 |
|------|------|------|
| **分片查询默认页大小** | 1000 条 | `ShardingTaskBo.limitSize` |
| **数据清理/归档批次** | 500 条/次 | data-clean / data-fix / archive |
| **消息批量上限** | 100,000 条 | SpEL 默认 `limitCount` |
| **PCM 全量导出** | 100 行/批（prod） | `caijiajia.pcm.fullexport.line.size` |
| **期供修复批次** | 5000 条 | `TermFixConfig.limit` |

---

## 数据库约束

> 通用数据库规范（表结构、索引、DDL 变更流程）见 [数据库规范](standards/database.md)。以下仅列出 loancore 特有的约束。

| 约束项 | 说明 | 影响 |
|--------|------|------|
| **字符集不一致** | 核心表 utf8（3 字节），批量表 utf8mb4 | 4 字节字符（emoji）在核心表不支持 |
| **金额精度** | `decimal(19,0)` — 以分为单位存储 | 不支持小数分，需前端转换 |
| **利率精度** | `decimal(12,8)` | 8 位小数 |
| **JPA 乐观锁** | 所有实体含 `jpa_version` 字段 | 并发写时抛 `OptimisticLockException` |
| **还款历史长度** | `repay_hst` ≤ 36 字符 | 最多记录 36 期还款历史 |
| **billNo 唯一约束** | `cls_loan.bill_no` 唯一 | 重复 billNo 会报约束冲突 |
| **附加信息长度** | `attach_info` ≤ 4000, `coup_info` ≤ 1000 | 超长内容需截断 |

### 分库分表规则

| 维度 | 规则 |
|------|------|
| **分片键** | `uid`（用户 ID）—— 所有核心表统一按 uid 分库 |
| **分库数** | 2 库（ds_0, ds_1），默认路由 ds_0 |
| **分片表** | account, cls_loan, cls_term, cls_order, cls_loan_def, cls_loan_ext, cls_loan_log, cls_loan_reg, cls_loan_tag, cls_term_ext, cls_term_log, cls_term_tag, cls_ledger_seq, cls_sub_loan, cls_sub_term 等 |
| **批量任务分片** | `batch_job_data`, `batch_skip_record` 按 `shard_num` 分 2 库 |
| **分片算法** | `UidShardingDatabaseAlgorithm`, `UidShardingTableAlgorithm` |

---

## 业务约束

### 状态机约束

| 规则 | 描述 | 强制位置 |
|------|------|---------|
| **可还款状态** | 仅 N（正常）、O（逾期）、T（终止）可发起还款 | `LoanStatus.canRepayStatus()` |
| **终态写保护** | `isEnd = true` 的借据禁止任何写操作 | `TagManager`, `LoanManager`, `RepayManager`, `StmtManager` |
| **归档写保护** | 已归档期供禁止写操作 | `ClsTermArchContext` |
| **并发变更互斥** | 存在未完成 LoanReg 时拒绝新变更 | `LoanManager.checkJourneyLoanReg(billNo)` |
| **日切排除范围** | 日切不处理 `bank = 'FOCUS_LOAN'` 的借据 | `CutDayPrepareDataProvider` |

### 字段校验约束（API 层）

> 通用 API 规范见 [API 规范](standards/api.md)。以下为 loancore 特有的字段校验。

| 字段 | 最大长度 | 校验方式 |
|------|---------|---------|
| uid | 36 | `@Length` |
| name | 100 | `@Length` |
| phone | 20 | `@Length` |
| reserveNo | 45 | `@Length` |
| channel | 20 | `@Length` |
| reason | 256 | `@Length` |
| memo | 256 | `@Length` |
| operator | 36 | `@Length` |

---

## 外部依赖约束

### 内部服务

| 依赖 | 约束 | 说明 |
|------|------|------|
| **所有 Feign Client** | 10s 超时 | 无按服务定制，共享全局 Ribbon 配置 |
| **EgressGateway** | 统一出口网关 | 外部系统调用均经此网关 |
| **confplus 配置中心** | 开关控制 | loancore/loancoreapi 启用，loancorejob/loancoreopr 未启用 |

### 中间件

| 中间件 | 约束 | 说明 |
|--------|------|------|
| **Kafka** | offset = latest | 新消费者组丢失历史消息 |
| **Kafka 认证** | SCRAM-SHA-256 / SASL_PLAINTEXT | 凭证通过环境变量注入 |
| **RabbitMQ** | 无 RPC 超时配置 | `mqRPCTimeout` 被注释 |
| **ZooKeeper** | 硬编码 IP | 环境切换需改配置 |

> 环境清单及发布流程见 [环境配置](architecture/environments.md)

---

## 已知技术债

### 高风险

| 位置 | 问题 | 影响 |
|------|------|------|
| `RevokeTrial.java` | 多处 FIXME：GL 反转字段未重新计算，计提未处理 | 撤销场景可能产生错误账务分录 |
| `PaymentHier.java` | blockCode 和 ageCode 未回溯 | 撤销后借据标记可能不正确 |

### 中风险

| 位置 | 问题 |
|------|------|
| `ProductServiceImpl.java` | 多处 TODO，cycleTypeMap 被注释 |
| `ParameterFacility.java` | 方法等待其他人完成（TODO） |
| `CompenManager.java` | 补偿流程返回空字符串（TODO） |
| `SubLoanManager.java` | 补偿退款和独立逻辑未实现 |

### 废弃接口

| 废弃项 | 说明 |
|--------|------|
| `TnqBillClient` | 整个接口 `@Deprecated` |
| `RepayClientV2` 全部方法 | 3 个方法均 `@Deprecated` |
| `TfmRepayPlansClient` | 类级别 `@Deprecated` |
| `RepayClient.repay()` | 方法 `@Deprecated` |

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [技术架构](technical-architecture.md) - 技术选型
- [编码基线](coding-baseline.md) - 代码规范
