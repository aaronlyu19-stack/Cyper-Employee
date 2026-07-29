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
        REST[REST API<br/>11 个 Controller]
        MQ_IN[RabbitMQ Consumer<br/>15 个队列]
        JOB[定时任务<br/>23 个 Job]
    end

    subgraph 业务编排层
        BizFlow[BizFlow 流程引擎<br/>借款提交/路由]
        Resolver[Resolver 工厂<br/>试算/提交校验]
    end

    subgraph 业务服务层
        Match[撮合服务 v4]
        Route[路由服务 v3]
        Trial[试算服务]
        Commit[提交服务]
        Coupon[优惠券服务]
        Equity[权益服务]
    end

    subgraph 外部调用层
        SafetyRpc[SafetyRpc<br/>安全封装]
        Delegator[Delegator<br/>委托调用]
    end

    subgraph 数据访问层
        Mapper0[mapper/<br/>主库读写]
        Mapper1[mapper/<br/>从库只读]
        LDMapper[ldmapper/<br/>hbloandeal]
        TiDBMapper[tidbmapper/<br/>TiDB]
    end

    subgraph 基础设施
        Redis[(Redis<br/>缓存+分布式锁)]
        MQ_OUT[RabbitMQ/Kafka<br/>消息发送]
        S3[S3 存储]
    end

    subgraph 外部系统
        DB0[(MySQL 主库)]
        DB1[(MySQL 从库)]
        DB3[(hbloandeal)]
        DB4[(TiDB)]
        ExtSvc[17+ 外部微服务]
    end

    REST --> BizFlow
    REST --> Resolver
    MQ_IN --> Commit
    JOB --> Match

    BizFlow --> Match
    BizFlow --> Route
    BizFlow --> Trial
    BizFlow --> Commit

    Match --> SafetyRpc
    Route --> SafetyRpc
    Trial --> SafetyRpc
    Commit --> SafetyRpc
    Coupon --> Delegator

    SafetyRpc --> Delegator
    Delegator --> ExtSvc

    Match --> Mapper0
    Route --> Mapper1
    Commit --> Mapper0
    Commit --> LDMapper
    Commit --> TiDBMapper

    Match --> Redis
    Route --> Redis
    Commit --> MQ_OUT
```

---

## 技术选型

### 核心框架

| 技术 | 用途 |
|------|------|
| **Spring Boot** | 应用框架 |
| **Spring Cloud** | 微服务（Eureka 服务发现、Feign 服务调用） |
| **MyBatis** | ORM 框架（多数据源） |
| **ModelMapper** | DTO 对象转换 |
| **Guava** | 工具库（集合、缓存、并发工具） |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库（4 个数据源） | 主从分离，慢 SQL 阈值 5000ms |
| **TiDB** | 分布式数据库（冷备查询） | 用于 t_lend_apply 等大表冷热分离 |
| **Redis** | 缓存 + 分布式锁 | 通过 redisplus 配置分布式锁 |
| **RabbitMQ** | 消息队列（核心业务消息） | 15 个消费队列，XML 配置绑定 |
| **Kafka** | 事件流（费用日志、追踪） | 多集群支持，消息体压缩(gz) |
| **RocketMQ** | 路由日志采集 | decisionflow 集群 |
| **S3** | 对象存储 | 存放加密证书等信息 |

### 公司中间件/框架

| 组件 | 用途 |
|------|------|
| **bizflow** | BizFlow 流程引擎，驱动借款提交和路由流程 |
| **confplus-starter** | 动态配置管理（@AppConf） |
| **schedulerplus-starter** | 定时任务调度 |
| **jasmine-starter** | 流量控制/限流 |
| **redisplus** | Redis 增强（分布式锁） |
| **trade-logmonitor** | 交易日志监控 |
| **decisionflow-boot-client** | 决策引擎客户端 |
| **contract-sdk** | 合同 SDK |
| **applycenter-sdk** | 申请中心 SDK |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Delegator/SafetyRpc → DAO/External**

- **Controller**：接口层，参数校验、调用 Service，共 11 个 Controller
- **Service**：核心业务逻辑，按业务流程组织（撮合/路由/试算/提交）
- **Delegator**：外部服务调用委托层（`lendengine-client` 模块），封装 Feign 客户端
- **SafetyRpc**：安全 RPC 封装层，内置降级兜底、异常处理
- **DAO**：数��访问层，三套 MyBatis Mapper 对应不同数据源

### 2. BizFlow 流程编排

系统核心业务（借款提交、资方路由）通过公司 BizFlow 流程引擎编排，支持流程暂停/恢复、异步回调、状态持久化。

**核心流程**：

| 流程名称 | BizFlow Key | 节点数 | 资产类型 |
|---------|-------------|--------|---------|
| 重资产借款提交 | `PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate` (v14) | 27+ | 重资产 |
| 轻资产借款提交 | `PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate` (v7) | 24 | 轻资产 |
| 重资产路由 | `PF-lendbiz20201104101455_migrate` (v2) | 19 | 重资产 |
| 轻资产路由 | `PF-lendbiz20220927110454_migrate` (v11) | - | 轻资产 |
| 重资产风控审核 | `PF-subflow-2024-01-161705371812981` (v1) | - | 重资产 |
| 重资产资方放款 | `PF-subflowLendEngine_LendApply_HeavyAsset_LendProcess_migrate` (v7) | - | 重资产 |

**流程节点实现**：每个节点为 `lendapply/bizflow/process/commit/` 下的独立 Service 类（如 `BfXxxModule`）。

### 3. 工厂 + 策略模式

**试算**：`TrialResolverFactory` 根据资产类型分发到不同 Resolver：
- `HeavyTrialV2Resolver` — 重资产试算
- `LightTrialV2Resolver` — 轻资产试算
- `PreLendTrialResolver` — 预借款试算
- `FeeCalculatorTrialResolver` — 算费兜底

**提交校验**：`LendResolverFactory` 根据 bizType 分发到不同 Resolver（CashLendResolver、AlLendResolver 等 10 种）

**优惠券**：工厂 + 策略模式按业务场景（HB_PAY/FLASH_PAY/DCP）差异化过滤

### 4. Delegator 委托模式

所有外部微服务调用通过 `lendengine-client` 模块的 Delegator 类封装，提供：
- 统一的异常处理
- 便于 Mock 测试
- 调用隔离

### 5. 消息驱动架构

**RabbitMQ 消费者**（`LendengineConsumer`，15 个队列）：
- `loanAuditResult` — 风控审核结果回调
- `dockingLendResult` — 资方放款结果回调
- `contractSignResult` — 合同签署结果回调
- `equityOrderCreate` — 权益订单创建
- `bizFlowDelayPull` — BizFlow 延迟拉取
- 其他 10 个业务回调队列

**生产者**：
- `LendengineProducer` — RabbitMQ 业务消息
- `KafkaLendCostProducer` — Kafka 费用日志
- `LendEngineTrackingProducer` — 埋点追踪

### 6. 经营计划（PlanBizSystemTriggerService）

借款撮合阶段通过 `BizSystemTriggerService.dealSystemPlanV2()` 获取重资产借款方案，由外部经营计划平台编排执行。

---

## 数据访问

### 多数据源配置

| 数据源 | 数据库 | 用途 | 事务支持 | Mapper 包 |
|--------|--------|------|---------|-----------|
| Database 0 | lendengine（主库） | 读写 | 是 | `mapper/` |
| Database 1 | lendengine（从库） | 只读 | 否 | `mapper/`（复用） |
| Database 2 | lendfacade | 废弃 | 否 | `lendfacade.mapper/` |
| Database 3 | hbloandeal | 历史数据 | 否 | `ldmapper/` |
| Database 4 | lendengine（TiDB） | 冷备查询 | 否 | `tidbmapper/` |

**数据库凭证**：通过 Vault 管理，不在配置文件中明文存储。

### 缓存策略

- **路由缓存**：路由结果缓存到 Redis，通过 `lendengine_lend_route_v4` 配置控制
- **头寸缓存**：`LendBankTcCacheSaveJob` 定时将银行头寸数据写入 Redis
- **通行模型缓存**：`PassModelCacheService` 缓存模型评分结果
- **分布式锁**：通过 redisplus 实现，用于借款提交幂等控制、额度扣减等场景

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式见 [系统集成模式](architecture/integration-patterns.md)。以下仅列出本系统的调用概况。

本系统通过 Delegator 模式调用 17+ 个外部微服务，主要调用关系：

| 上游服务 | Delegator 类 | 核心接口 |
|---------|-------------|---------|
| loan | LoanDelegator | 订单创建、额度查询 |
| feecalculator | FeeCalculatorDelegator | 试算、额外费用 |
| coupon | CouponDelegator | 可用优惠券、优惠券详情 |
| user | UserDelegator | 用户信息 |
| riskbizcore | AntiFraudFeignClientDelegator | 反欺诈策略 |

### 消息队列

| 中间件 | 用途 | 说明 |
|--------|------|------|
| RabbitMQ | 核心业务回调（审核/放款/签约结果） | 15 个消费队列，XML 配置绑定 |
| Kafka | 费用日志采集 | 多集群配置，消息压缩 |
| RocketMQ | 路由日志采集 | decisionflow 集群 |

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 路由并发查询 | 线程池 | `routerExecutor`（50-200 线程） |
| 通用异步任务 | 线程池 | `taskExecutor`（20-100 线程） |
| 优惠券并发试算 | 线程池 | `couponExecutor`（50-100 线程） |
| 调度扩展 | 线程池 | `schedulerExt`（50-500 线程） |
| 借款提交幂等 | 分布式锁 | Redis + bizSerial 维度 |

### 灰度发布

通过 `LEGraySwitchUtil` + `LEFunSwitchCode` + `funGraySwitchNew` 配置实现功能灰度控制，支持按用户 ID 白名单、前缀匹配、全量放开三种模式。

### 流程追踪

- `@FlowNode` 注解标记流程节点
- `LogMonitorUtil` + trade-logmonitor 实现交易日志监控
- Kafka 异步采集费用日志

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略
