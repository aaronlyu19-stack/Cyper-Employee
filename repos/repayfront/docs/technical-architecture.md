# 技术架构

> **维度 2.3**：分层设计、技术选型、架构模式
>
> **本文档职责**：描述"系统怎么设计的"——技术选型详情、分层架构、架构模式、数据访问策略、服务调用方式
>
> **不在本文档范围**：模块/包目录 → `structure.md`；分库分表规则 → `constraints.md`；编码 Do/Don't → `coding-baseline.md`

---

## 整体架构

### 分层架构图

```mermaid
graph TB
    subgraph 接入层
        API[REST API<br/>Controller]
        MQ_IN[MQ Consumer<br/>RepayAuditSubmitConsumer<br/>AuditPolicyUpdateConsumer]
    end

    subgraph 业务层
        SVC[Service 层<br/>repayfront-service]
        AUDIT[Audit 层<br/>repayfront-audit]
    end

    subgraph 流程编排层
        BIZFLOW[BizFlow 编排<br/>PlanBizSystemTriggerService]
        PREDICATE[Predicate 校验链<br/>还款校验/置灰/规则]
    end

    subgraph 基础设施层
        REPO[Repository 层<br/>IBizMapRepository<br/>IAuditPolicyRepository<br/>IAuditRecordRepository]
        CLIENT[外部 Client<br/>Delegator + ServiceClient]
        BPM[BPM 客户端<br/>IBpmClient]
        MQ_OUT[MQ Producer<br/>IRepayMqProducer]
        LOCK[分布式锁<br/>IPaymentDistributedLock]
        CONFIG[配置收集<br/>IAccountingConfigGather<br/>IFundConfigGather]
    end

    subgraph 外部依赖
        DB[(MySQL<br/>repayfront)]
        REDIS[(Redis)]
        RABBIT[RabbitMQ]
        EXT_SYS[14+ 上游系统<br/>loancore/tradeorder<br/>cardengine/paymentengine<br/>等]
        OA[OA Plus BPM]
    end

    API --> SVC
    API --> AUDIT
    MQ_IN --> AUDIT
    SVC --> BIZFLOW
    BIZFLOW --> PREDICATE
    PREDICATE --> CLIENT
    PREDICATE --> CONFIG
    AUDIT --> REPO
    AUDIT --> BPM
    AUDIT --> MQ_OUT
    AUDIT --> LOCK
    SVC --> REPO
    SVC --> CLIENT
    REPO --> DB
    LOCK --> REDIS
    CLIENT --> EXT_SYS
    BPM --> OA
    MQ_OUT --> RABBIT
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 | 选型理由 |
|------|------|------|---------|
| **Spring Boot** | caijiajia springboot-parent 1.0.0.RELEASE | 应用框架 | 公司统一技术栈 |
| **MyBatis + MyBatis Dynamic SQL** | 1.1.4 | ORM 框架 | 类型安全的动态 SQL 构建，公司标准 |
| **Feign** | 公司封装版本 | HTTP 微服务调用 | 公司统一 RPC 框架 |
| **ModelMapper** | 2.3.6 | 对象映射 | 历史遗留，新代码使用 MapStruct |
| **MapStruct** | 1.5.3.Final | 对象映射 | 编译期生成映射代码，零反射开销 |
| **BizFlow (biz-plan-exec)** | 公司内部组件 | 流程编排 | 支持可配置的校验流程编排 |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库（repayfront 库） | 单数据源，Vault 凭证管理，连接地址 `${mysql.address.repayfront}/repayfront` |
| **Redis** | 分布式锁、幂等控制 | distributed-lock-redis-starter 封装 |
| **RabbitMQ** | BPM 审批结果消费、审核结果/监控消息发送 | rabbitmq-starter 封装，2 个 Consumer（不同 ConsumerGroup 监听同一 Topic），3 次重试+死信队列 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Repository → MyBatis Mapper**

- **Controller**（repayfront 模块）：接口层，接收 HTTP 请求，参数转换，调用 Service
- **Consumer**（repayfront 模块）：MQ 消费层，消费 BPM 审批结果消息，调用 Service 处理
- **Service**（repayfront-service / repayfront-audit）：业务逻辑层，编排校验流程、执行审核、管理策略
- **Repository**（repayfront-util）：数据访问抽象层，每个业务域一套 Interface → Impl → DAO 三层结构
- **MyBatis Mapper**（repayfront-util）：底层数据操作，由 MyBatis Generator 自动生成

### 2. BizFlow 流程编排模式

**核心思想**：将还款校验/置灰等复杂校验流程拆解为多个独立的 Predicate 节点，通过 BizFlow（PlanBizSystemTriggerService）编排执行。

**流程编排**：
```
BizFlow Plan（还款校验计划）
├── Node 1: CheckDownGradingPredicate（降级检查）
├── Node 2: CheckAvailableRepaymentPredicate（可用性检查）
├── Node 3: CheckStagePlanNoPredicate（分期方案校验）
├── Node 4: CheckSameFundPartyPredicate（资金方校验）
├── ...（按 BizKey 配置的节点序列）
└── Node N: 最终结果汇总
```

**线程池配置**：
- BizFlow 专用线程池：corePoolSize=50, maxPoolSize=50, queueCapacity=1000, keepAlive=300s
- 置灰检查线程池（grayConfigCheckTaskExecutor）：corePoolSize=10, maxPoolSize=20, queueCapacity=1000, keepAlive=300s, AbortPolicy

**使用的 BizFlow 业务键**（`BizFlowBizKeyConstant`）：
- 还款校验（订单制/账期制）
- 还款置灰检查（按模式）
- 还款规则配置查询

### 3. Repository 模式

**模式**：`Service → IRepository（接口）→ RepositoryImpl（实现）→ DAO（MyBatis Dynamic SQL 封装）→ Mapper`

```
IXxxRepository (接口，定义业务语义方法)
    └── XxxRepositoryImpl (实现，注入 DAO)
            └── XxxDao (MyBatis Dynamic SQL 查询构建)
                    └── TXxxMapper (MyBatis Generator 生成)
```

**三个业务域**：
- `bizmap/` - 白名单（biz_map 表 + biz_map_change_log 表）
- `auditpolicy/` - 审核策略（audit_policy 表）
- `auditrecord/` - 审核记录（audit_record 表 + pre_audit_record 表）

### 4. 外部调用二层封装

**Delegator 层**（repayfront-util/client/delegate/）：
- 直接包装 Feign SDK，薄封装，不含业务逻辑
- 如 `TradeOrderFeignDelegator`、`LoanFeignDelegator`、`CardFeignDelegator`

**ServiceClient 层**（repayfront-service/client/）：
- 业务级封装，包含参数转换、异常处理、降级逻辑
- 如 `PaymentClient`、`LoanCoreClient`、`RiskAccountEngineClient`

---

## 数据访问

### 读写分离

没有。系统使用单数据源，所有读写操作指向同一 MySQL 实例。

### 缓存策略

系统未使用 Redis 作为数据缓存。Redis 仅用于：
- **分布式锁**：还款审核提交时的并发控制（`IPaymentDistributedLock`）
- **幂等控制**：MQ 消费幂等（`RepayAuditSubmitIdempotentService`、`AuditPolicyUpdateIdempotentService`）

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式（超时配置、熔断降级、Fallback 代码）见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。以下仅列出本系统与标准的**差异配置**。

| 配置项 | 标准值 | 本系统值 | 原因 |
|--------|--------|---------|------|
| Feign SDK 引入位置 | service 模块 | repayfront-util 模块（Delegator）+ repayfront-service 模块（Client） | 基础设施调用与业务逻辑分离 |

**外部系统调用汇总**（来源：功能文档分析）：

| 调用方 | 被调用系统 | 功能 |
|--------|-----------|------|
| 还款校验 | loancore、tradeorder、cardengine、paymentengine、channelcore、accountbalance、fundwall、riskaccountengine、coupon、assemblingengine、accountingconfig | 订单/分期/银行卡/支付/渠道/余额/资金/管制码/优惠券/产品配置/账务规则 |
| 提前结清审核 | loancore、tradeorder、FeatureHub | 订单信息、特征数据查询 |
| BPM 审批 | OA Plus (BPM) | 提交审批、查询审批状态 |
| 策略管理 | Magic 平台 | 客群下拉选项 |

### 消息队列

> 部门标准 RabbitMQ 实现模式见 [系统集成模式](architecture/integration-patterns.md)。以下仅列出本系统的 MQ 使用概况。

| 角色 | Topic | ConsumerGroup | 用途 | 差异 |
|------|-------|--------------|------|------|
| Consumer | BPM 审批结果 Topic | repayfront_repay_audit_submit | 还款审核 BPM 审批结果消费 | 3次重试+退避+死信队列 |
| Consumer | BPM 审批结果 Topic | repayfront_audit_policy_update | 策略变更 BPM 审批结果消费 | 同一 Topic 不同 ConsumerGroup |
| Producer | repay_audit_result | - | 审核结果通知下游 | - |
| Producer | repay_audit_monitor | - | 审核监控消息 | - |

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 还款审核提交 | 分布式锁 | Redis + `IPaymentDistributedLock`，防止同一笔订单并发审核 |
| BPM 消息消费 | 幂等控制 | `RepayAuditSubmitIdempotentService` / `AuditPolicyUpdateIdempotentService` |
| 还款校验 | 线程池并行 | BizFlow 线程池（50核心/50最��），多个校验节点并行执行 |
| 置灰检查 | 异步线程池 | grayConfigCheckTaskExecutor（10核心/20最大），AbortPolicy 拒绝策略 |

### 数据库优化

> 通用数据库优化规则（索引、深分页、批量操作）见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- 没有

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略