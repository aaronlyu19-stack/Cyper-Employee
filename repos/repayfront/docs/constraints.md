# 技术与业务约束

> **维度 2.6**：技术限制、业务规则、合规要求
>
> **本文档职责**：记录"系统的红线和限制"——性能约束、容量约束、状态机约束、外部依赖约束、已知技术债
>
> **不在本文档范围**：编码规范 → `coding-baseline.md`；表结构 → `data-relationships.md`；架构设计 → `technical-architecture.md`

---

## 技术约束

### 性能约束

没有。代码中未发现显式的性能指标定义或 SLA 配置。

### 容量约束

| 资源 | 限制 | 说明 |
|------|------|------|
| **BizFlow 线程池** | corePoolSize=50, maxPoolSize=50, queueCapacity=1000 | 还款校验流程编排专用线程池 |
| **置灰检查线程池** | corePoolSize=10, maxPoolSize=20, queueCapacity=1000 | grayConfigCheckTaskExecutor，AbortPolicy 拒绝策略 |
| **预审规则批量更新** | 单次最多 20 条 | `@Size(max = 20)` 限制 |

### 技术限制

| 限制项 | 说明 | 影响 |
|--------|------|------|
| **单库单表** | 系统未分库分表，所有表在 repayfront 库 | 数据量增长后可能需要治理 |
| **无数据缓存** | Redis 仅用于分布式锁和幂等控制，不做数据缓存 | 高频查询直接走 DB |
| **无读写分离** | 单数据源，所有读写操作指向同一 MySQL 实例 | 读压力全在主库 |
| **乐观锁** | audit_record、audit_policy、biz_map 表使用 edition 字段做乐观锁 | 并发更新可能导致更新失败需重试 |

---

## 业务约束

### 业务规则

| 规则 | 描述 | 约束类型 | 违反后果 |
|------|------|---------|---------|
| 审核记录不可重复提交 | 同一用户同一订单在 AUDITING 状态下不能重复提交审核 | 硬约束 | 分布式锁拒绝 |
| 审核终态不可回退 | ACCEPTED/REJECTED 为终态，不可回退到 AUDITING | 硬约束 | 状态机约束 |
| 策略优先级唯一 | 同一优先级不允许重复 | 硬约束 | 创建/更新失败 |
| 策略变更需 BPM 审批 | 审核策略的新增/修改/上下线/删除需通过 BPM 审批 | 硬约束 | 需等待审批通过 |
| 策略变更不可重复提交 BPM | 已有正在审核中的 BPM 工单时不允许重复提交 | 硬约束 | 错误码 20105 |
| 固定预审规则不可删除 | FIXED 类型规则（priority 1-10）不可删除、不可调整优先级 | 硬约束 | 操作拒绝 |
| 自定义预审规则优先级范围 | CUSTOM 类型规则优先级范围 11-100 | 硬约束 | `@Min(1) @Max(100)` 校验 |
| 预审命中即停 | 预审规则按优先级顺序匹配，命中第一条即停止 | 逻辑约束 | 后续规则不再执行 |
| 白名单键值唯一 | 同一 biz_key + biz_value 组合唯一 | 硬约束 | 唯一性约束 |
| 白名单变更需记录日志 | 白名单的每次变更需写入 biz_map_change_log | 硬约束 | 审计要求 |
| 审核提交必须全部需人工审核 | 提交还款审核时，必须均为需要人工审核的订单 | 硬约束 | 错误码 21005 |

### 数据约束

> 通用数据校验规则（手机号、身份证、银行卡格式等）见 [数据库规范](standards/database.md)。以下仅列出本系统特有的数据约束。

| 字段 | 约束 | 校验位置 | 错误提示 |
|------|------|---------|---------|
| uid | `@NotBlank` | RepayAuditSubmitReq / RepayAuditPreSubmitReq / RepayToolCheckReq 等 | "uid 不能为空" |
| bizSerial | `@NotBlank` | RepayAuditSubmitReq / RepayAuditPreSubmitReq | "bizSerial 不能为空" |
| repayCategory | `@NotNull` | RepayAuditSubmitReq 内嵌对象 | "repayCategory 不能为空" |
| repayElementNo | `@NotBlank` | RepayAuditSubmitReq 内嵌对象 | "repayElementNo 不能为空" |
| repayAmount | `@NotNull` | RepayToolCheckV2Req | "还款金额不能为空" |
| repayChannelSource | `@NotBlank` | RepayToolCheckV2Req | "还款渠道来源不能为空" |
| featureSubjectDomain | `@Pattern(^(UID\|STG_ORD_NO)$)` | PreAuditPolicyBatchUpdateReq | "特征主题域只支持UID或STG_ORD_NO" |
| featureCalculationRule | `@Pattern(^(>\|>=\|==\|<\|<=\|!=)$)` | PreAuditPolicyBatchUpdateReq | "特征计算规则只支持>、>=、==、<、<=、!=" |
| status（预审规则） | `@Pattern(^(ONLINE\|OFFLINE)$)` | PreAuditPolicyBatchUpdateReq | "规则状态只支持ONLINE或OFFLINE" |
| priority（预审规则） | `@Min(1) @Max(100)` | PreAuditPolicyBatchUpdateReq | "优先级范围1-100" |
| rules（预审规则列表） | `@Size(max = 20)` | PreAuditPolicyBatchUpdateReq | "规则列表最多20条" |
| operator | `@Size(max = 50)` | PreAuditPolicyBatchUpdateReq | "操作人长度不能超过50" |
| ruleName / ruleId / featureName | `@Size(max = 100)` | PreAuditPolicyBatchUpdateReq | "长度不能超过100" |
| description（预审规则） | `@Size(max = 500)` | PreAuditPolicyBatchUpdateReq | "规则描述长度不能超过500" |

### 时间约束

没有。代码中未发现显式的业务时间限制配置（如支付超时、宽限期等），相关时间约束由上游系统控制。

---

## 合规要求

### 数据安全

没有。代码中未发现显式的敏感数据加密或日志脱敏逻辑。数据库凭证通过 Vault 管理。

### 审计要求

| 审计项 | 实现方式 | 说明 |
|--------|---------|------|
| **白名单变更** | biz_map_change_log 表 | 记录每次白名单的新增/修改/失效操作，包含变更类型和操作人 |
| **审核流程** | audit_record 表 | 记录审核提交人、审批人、审批时间、审批备注 |
| **BPM 审批** | BPM 流程 | 策略变更和还款审核通过 BPM 审批，BPM 系统保留审批记录 |
| **全链路追踪** | repay_flow_id 字段 | 审核记录和预审记录通过 flow_id 关联，支持全链路追踪 |

### 监管要求

没有。系统为内部审核流程系统，不直接对接外部监管要求。

---

## 依赖约束

### 上游系统约束

> 通用 Feign 超时/熔断配置见 [系统集成模式](architecture/integration-patterns.md)。以下仅列出本系统特有的依赖约束。

| 上游系统 | 约束 | 影响 | 应对策略 |
|---------|------|------|---------|
| **OA Plus (BPM)** | BPM 审批为异步流程，结果通过 MQ 回调 | 审核记录创建后处于 AUDITING 状态直到 BPM 回调 | MQ 消费 + 幂等控制 + 分布式锁 |
| **FeatureHub** | 预审自定义规则依赖 FeatureHub 特征查询 | 特征查询失败影响预审判定 | 灰度开关 `repayfront_use_featurehub_online_gray_config` 控制 |
| **loancore / tradeorder** | 订单和分期信息查询 | 订单不存在时审核失败 | 错误码 21000 / 21001 |

### 下游系统约束

| 下游系统 | 约束 | 影响 | 应对策略 |
|---------|------|------|---------|
| **收银台/还款引擎** | 依赖 repayfront 的还款校验结果 | 校验不通过则还款被拒绝 | Feign 接口返回结构化校验结果 |
| **审核结果订阅方** | 依赖 MQ 消息通知审核结果 | 消息消费失败影响下游处理 | MQ 重试 + 死信队列 |

### 并发控制约束

| 场景 | 锁类型 | 锁键格式 | 说明 |
|------|--------|---------|------|
| **还款审核提交** | 分布式锁（阻塞） | `REPAY_FRONT:repayAuditSubmit:{bizSerial}` | 防止同一业务流水号并发审核 |
| **审核策略变更** | 分布式锁（阻塞） | `REPAY_FRONT:AuditPolicyUpdate:none` | 全局锁，防止策略并发变更 |
| **白名单更新** | 分布式锁（阻塞） | `REPAY_FRONT:whiteListUpdate:{uid}` | 防止同一用户白名单并发更新 |
| **BPM 审核结果消费** | 幂等控制 | `RepayAuditSubmitIdempotentService` | 内部使用分布式锁保证幂等 |
| **BPM 策略变更结果消费** | 幂等控制 | `AuditPolicyUpdateIdempotentService` | 内部使用分布式锁保证幂等 |

---

## 环境约束

> 部门统一的环境配置、发布流程见 [环境配置](architecture/environments.md)。以下仅列出本系统特有的环境约束。

没有。系统遵循部门统一的环境配置和发布流程。

---

## 变更约束

### 接口变更

> 通用接口变更规则见 [API 规范](standards/api.md)。以下仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 说明 |
|---------|------|------|
| **还款校验接口** | 新版本通过 URL 后缀 `/v2` 区分 | 如 `/repaySubmit/check` → `/repaySubmit/check/v2`，`/repayTool/check` → `/repayTool/check/v2` |
| **Feign Client 方法** | 版本化方法名 | 如 `repayCheckV2_0_0()`，调用方需适配方法名变更 |

### 数据库变更

> 通用 DDL 变更规则见 [数据库规范](standards/database.md)。以下仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 说明 |
|---------|------|------|
| **biz_map.status 字段** | 新增字段需向下兼容 | 历史数据 status=NULL 视为 ACTIVE，不可做 NOT NULL 约束 |
| **audit_policy.edition 字段** | 乐观锁版本号 | 更新策略时必须携带 edition 做乐观锁校验，过期则返回错误码 20106 |

---

## 错误码清单

| 错误码 | 说明 | 触发场景 |
|--------|------|---------|
| 10000 | 不支持的业务类型或无可用的枚举值 | 请求参数中的枚举值不在合法范围 |
| 10100 | 时间取值范围不合法 | 结束时间早于开始时间 |
| 20000 | 数据库 DML 操作失败 | 更新/删除无影响行（乐观锁冲突等） |
| 20002 | 数据库非法操作 | 违反数据操作规则 |
| 20100 | 章节编码有误 | 审核策略配置错误 |
| 20101 | 选项编码有误 | 审核策略配置错误 |
| 20102 | 审核策略有误 | 审核策略配置错误 |
| 20103 | 当前操作不支持 | 不支持的策略操作类型 |
| 20104 | 审核策略版本有误 | 乐观锁版本不匹配 |
| 20105 | 审核规则变更已存在审核中的 BPM 工单 | 重复提交策略变更 BPM |
| 20106 | 数据已过期 | 策略 edition 过期，需重新获取最新数据 |
| 21000 | 根据借款订单号未找到订单 | 订单不存在或已失效 |
| 21001 | 根据还享花账期未找到账单 | 账期不存在 |
| 21005 | 提交审核时必须均为需人工审核的订单 | 混合了自动通过和需人工审核的订单 |
| 22001 | 系统没有找到合适的订单 | 还款校验时订单/分期信息缺失 |
| 22002 | 还款工具检查流程执行异常 | BizFlow 执行异常 |

---

## 相关文档

- [系统概览](overview.md) - SLA 承诺
- [技术架构](technical-architecture.md) - 技术选型
- [编码基线](coding-baseline.md) - 代码规范