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
        API[REST API<br/>16 个 Controller]
        MQ[MQ Consumer<br/>PaymentEngineConsumer]
        Job[定时任务<br/>PayResultQueryJob 等]
    end
    
    subgraph 应用层
        Controller[Controller]
        Service[Service<br/>BindCardServiceImpl 等]
        BizFlow[业务流编排<br/>BizFlowNewTask / BizTask]
    end
    
    subgraph 基础设施层
        Mapper[MyBatis Mapper]
        Cache[Redis]
        MQProducer[RabbitMQ Producer]
        ExtFeign[External Feign<br/>paymentengine-client]
    end
    
    subgraph 外部依赖
        DB[(MySQL<br/>paymentengine)]
        RedisDB[(Redis)]
        RabbitMQ[RabbitMQ]
        External[外部系统<br/>payment/cardengine/...]
    end
    
    API --> Controller
    MQ --> Service
    Job --> Service
    Controller --> Service
    Service --> BizFlow
    Service --> Mapper
    Service --> ExtFeign
    BizFlow -->|新流程| TriggerSvc[BizSystemTriggerService]
    BizFlow -->|老流程| FlowClient[BizFlowClient]
    Mapper --> DB
    Cache --> RedisDB
    MQProducer --> RabbitMQ
    ExtFeign --> External
```

---

## ���术选型

### 核心框架

| 技术 | 版本 | 用途 |
|------|------|------|
| **Spring Boot** | 继承自 springboot-parent 1.0.0.RELEASE | 应用框架 |
| **MyBatis** | 随 springboot-parent | ORM 框架 |
| **Spring Cloud Feign** | 随 springboot-parent | HTTP 客户端 |
| **Springfox Swagger** | 2.9.2 | API 文档 |
| **Lombok** | 随 parent | 代码简化 |
| **Guava** | 29.0-jre | 工具库 |
| **Commons Lang3** | 3.10 | 字符串/对象工具 |
| **Commons Collections4** | 4.4 | 集合工具 |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库（paymentengine） | 通过 Vault 管理连接信息 |
| **Redis** | 缓存 | database=2 |
| **RabbitMQ** | 消息队列 | 2 个消费队列（pay.notify、bindCardResult） |
| **ZooKeeper** | SchedulePlus 分布式调度 | 用于定时 Job 协调 |
| **OSS** | 对象存储 | Aliyun OSS |
| **Vault** | 密钥管理 | 数据库密码等敏感信息 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Repository（Mapper）**

- **Controller**：接口层，参数接收与响应封装，调用 Service
- **Service**：核心业务逻辑，包含流程编排调度
- **Repository（Mapper）**：数据访问层，MyBatis Mapper 操作数据库

### 2. 业务流编排（双通道）

系统最核心的架构模式是**新老业务流双通道编排**，通过 `configFunctions.checkNewBizFlowByUid()` 按 UID 灰度切换：

**新流程**：通过 `BizSystemTriggerService.dealSystemPlanV2` 触发，使用 bizKey 标识流程

**老流程**：通过 `BizFlowClient.runBizFlow` 触发，使用 flowCode 标识流程

```mermaid
flowchart LR
    Service --> Check{checkNewBizFlowByUid}
    Check -->|新流程| New[BizSystemTriggerService<br/>dealSystemPlanV2<br/>bizKey]
    Check -->|老流程| Old[BizFlowClient<br/>runBizFlow<br/>flowCode]
```

**流程 bizKey / flowCode 对照**：

| 场景 | 新流程 bizKey | 老流程 flowCode |
|------|--------------|----------------|
| 绑卡申请 | TRY_BIND_FLOW (try_bind_flow) | PaymentEngine_Common_Bind_Card_Apply_Flow_V1.0.0 |
| 绑卡确认 | CONFIRM_BIND_FLOW (confirm_bind_flow) | PaymentEngine_Common_Bind_Card_Handle_Flow_V1.0.0 |
| 设置默认卡 | DEFAULT_CARD_FLOW (default_card_flow) | PaymentEngine_Bind_Default_Card_Apply_Flow_V1.0.0 |
| 一键绑卡申请 | ONE_APPLY_V1_0_0 (one_apply_v1_0_0) | PaymentEngine_One_Click_Bind_Card_Apply_Flow_V1.0.0 |
| 一键绑卡确认 | ONE_HANDLE_V1_0_0 (one_handle_v1_0_0) | PaymentEngine_One_Click_Bind_Card_Handle_Flow_V1.0.0 |
| 绑卡确认子流程 | CONFIRM_SUB_BIND_FLOW (confirm_sub_bind_flow) | PaymentEngine_Bind_Card_Handle_Sub_Flow_V1.0.0 |
| 静默绑卡 | （仅新流程） | PF-tradebiz-paymentengine_no_code_bind_card_flow |
| 解绑卡 | （仅新流程） | PF-tradebiz-unbind_card_flow_v1 |
| 解绑卡校验 | （仅新流程） | PF-tradebiz-unbind_card_check_flow_v1 |
| 刷新签约卡 | （仅新流程） | PF-tradebiz-paymentengine_refresh_sign_card_flow |

### 3. 上下文模式（Context Pattern）

每个业务流程使用专属 Context 对象承载全流程数据：

- `BindCardApplyContext` - 绑卡申请上下文
- `BindCardConfirmContext` - 绑卡确认上下文
- `BindDefaultCardContext` - 设置默认卡上下文
- `NoCodeBindCardContext` - 静默绑卡上下文

### 4. 配置驱动（@AppConf）

通过 `PaymentengineConfigs`（@AppConf）集中管理 30+ 配置项，支持运行时动态调整：

- 灰度开关：`newBizFlowGrayUidConf`、`createContractGrayUidMap`、`cardToCustomercenterGrayUidMap`
- 错误码映射：`paymentengineFailCodeConfig`、`bizFlowDescMappingConfig`
- 业务配置：`depositAccountInfos`、`assetBankProductMapping`

---

## 数据访问

### ORM 框架

本系统仅使用 MyBatis（不使用 JPA），Mapper 接口位于 `paymentengine-repository` 模块。

**核心 Mapper**：
- `TCardTransMapper` - 银行卡交易表操作
- `TCardFeatureMapper` - 卡特征表操作
- `TContractTransMapper` - 协议记录表操作
- `TPayTradeMapper` - 支付交易表操作
- `PayTransLogMapper` - 支付日志表操作

### 缓存策略

使用 Redis（database=2）缓存，主要用于：
- 幂等校验缓存
- 配置信息缓存
- 灰度规则缓存

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。

本系统通过 `paymentengine-client` 模块的 Delegate/Delegator 模式封装外部 Feign 调用，对外部系统进行防腐隔离。

| 外部系统 | Delegate 类 | 用途 |
|---------|-------------|------|
| payment | PaymentFeignDelegate | 代扣/代付/查询 |
| pointcore | PointCoreFeignDelegate | 积分支付/查询 |
| accountbalance | AccountBalanceFeignDelegator | 余额支付/查询 |
| accountsettlement | AccountSettlementFeignDelegate | 结算操作 |
| accounting | AccountingFeignDelegator | 记账 |
| raisecredit | RaiseCreditFeignClient | 提额绑卡 |
| personas | PersonasClient | 用户画像 |

### 消息队列

> 部门标准 RabbitMQ 实现模式见 [系统集成模式](architecture/integration-patterns.md)。

| 方向 | Exchange | Queue | 用途 |
|------|----------|-------|------|
| 消费 | hbloandeal.exchange.payNotify | paymentengine.queue.pay.notify | 接收支付通知，并发=3 |
| 消费 | fundcore.verify.card.changeMsg | paymentengine.queue.bindCardResult | 接收绑卡结果，并发=3 |
| 生产 | paymentengine.exchange.cardbin.result | - | 卡 BIN 查询结果广播 |
| 生产 | paymentengine.exchange.bind.defaultCard | - | 绑定默认卡结果广播 |

MQ 配置通过 XML（`applicationContext.xml`）声明，不使用注解方式。

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 绑卡幂等 | bizSerial 唯一约束 | 数据库 UNIQUE KEY |
| 乐观锁 | edition 版本号 | card_trans.edtion 字段 |
| 定时任务分片 | 模数分片 | id % shardingTotal = shardingItem |

### 数据库优化

> 通用数据库优化规则见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- card_trans 表核心索引：`uk_biz`（bizSerial 唯一）、`uk_trs`（transSerial 唯一）、`idx_uid`
- 定时 Job 使用 `created_at` 范围 + `id` 模数分片查询，避免全表扫描

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略
