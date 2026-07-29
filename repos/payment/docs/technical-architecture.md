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
        API[REST API - Controller]
        Callback[支付回调 - CallbackController]
        Job[定时任务 - Job]
        MQ[MQ Consumer]
    end
    
    subgraph 业务层
        UserPay[用户支付服务 userpay]
        MerchPay[商户支付服务 merchpay]
        SignContract[签约服务 signcontract]
        Refund[退款服务 refund]
        Account[账户服务 account]
        Manage[配置管理 manage]
    end
    
    subgraph 渠道适配层
        PayChannel[支付渠道适配 paychannel]
        BizFlow[决策流路由 bizflow]
    end
    
    subgraph 基础设施层
        Client[外部调用 payment-client]
        Repo[数据访问 payment-repository]
        Cache[Redis 缓存]
        MQProd[MQ Producer]
    end
    
    subgraph 外部依赖
        DB[(MySQL payment)]
        Redis[(Redis)]
        RabbitMQ[RabbitMQ]
        PayGW[支付网关]
        ThirdPay[三方支付渠道]
    end
    
    API --> UserPay
    API --> MerchPay
    API --> SignContract
    API --> Refund
    API --> Account
    API --> Manage
    Callback --> UserPay
    Callback --> MerchPay
    Job --> UserPay
    MQ --> UserPay
    
    UserPay --> PayChannel
    MerchPay --> PayChannel
    SignContract --> PayChannel
    Refund --> PayChannel
    PayChannel --> BizFlow
    
    PayChannel --> Client
    UserPay --> Repo
    MerchPay --> Repo
    Account --> Repo
    
    Client --> PayGW
    Client --> ThirdPay
    Repo --> DB
    Cache --> Redis
    MQProd --> RabbitMQ
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 |
|------|------|------|
| **Java** | 17 | 编程语言 |
| **Spring Boot** | 2.0.6.RELEASE | 应用框架 |
| **MyBatis Dynamic SQL** | 1.1.4 | ORM 框架 |
| **MapStruct** | 1.5.5.Final | 对象映射 |
| **Lombok** | 1.18.30 | 代码简化 |
| **Swagger** | 2.9.2 | API 文档 |
| **Hibernate Validator** | - | 参数校验 |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库（读写分离：master + slave） | 主库 payment，从库 paymentSlave，另有 datahub 库 |
| **Redis** | 缓存、分布式锁 | 公司 redis-starter |
| **RabbitMQ** | 异步消息 | 公司 rabbitmq-starter |

### 外部调用框架

| 框架 | 版本 | 用途 |
|------|------|------|
| **Spring Cloud OpenFeign** | - | 内部系统 RPC 调用 |
| **Retrofit2** | 2.6.1 | 三方支付渠道 HTTP 调用 |

### 公司二方库

| 组件 | 用途 |
|------|------|
| framework-starter | 基础框架 |
| confplus-starter | 配置中心（@AppConf） |
| redis-starter | Redis 客户端 |
| distributed-lock-redis-starter | 分布式锁 |
| rabbitmq-starter | MQ 客户端 |
| sequence-starter | 序列号生成 |
| kms-starter | 密钥管理/加解密 |
| logmonitor-starter | 日志监控 |
| schedulerplus-starter | 分布式调度 |
| jasmine-starter | 监控指标 |
| pipeline4boot | 流程管道 |
| datapurge | 数据清理 |
| decisionflow-boot-common | 决策流引擎 |

### 三方支付渠道 SDK

| 渠道 | 依赖 |
|------|------|
| 通联支付 | allinpay-client |
| 银联 | chinapay-client |
| 京东支付 | jdpay-client |
| 富友支付 | fuiou-client |
| 连连支付 | lianlianpay-security（本地 jar） |
| 易宝支付 | 内部 Retrofit 封装 |
| 壹钱包 | 内部 Retrofit 封装 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Manager/Process → Repository**

- **Controller**：接口层，参数校验，调用 Service。按业务域分包（biz/mgr/fetchresult/obsolete）
- **Service**：业务层，核心业务逻辑编排。按领域分包（userpay/merchpay/signcontract/refund/account）
- **Process**：流程处理器，将复杂支付流程拆解为多步骤处理（如代扣流程、代付流程）
- **Client**：外部调用封装层，统一封装 Feign 和 Retrofit 调用
- **Repository**：数据访问层，MyBatis Mapper + DTO

### 2. 渠道适配模式

系统通过渠道适配层实现多支付渠道的统一接入：

```
PaymentController
  → UserPayService
    → DecisionService（决策流路由选择渠道）
    → PayChannelDelegator（渠道适配器）
      → YeeDelegator / YqbDelegator / AllinpayDelegator / ...
        → Retrofit HTTP / Feign 调用三方接口
```

每个渠道在 `payment-service/paychannel/{渠道名}/` 下有独立实现，通过统一接口 `Delegator` 对外暴露。

### 3. 决策流路由

支付渠道路由通过蚁盾决策流实现动态选择：

```
用户发起支付
  → BizFlow.execute（决策流执行）
  → 返回推荐渠道列表
  → 按优先级尝试扣款
  → 失败则切换下一渠道（渠道轮询）
```

配置项 `channelRouterConfig.contractSign` 提供兜底配置，`channelPollingConfig.contractSign` 控制最大重试次数。

### 4. 多主体数据分片

系统支持小贷/还呗等多主体数据路由：
- `PaymentTransXdPo`、`TransLogXdPo`、`TransShareLogXdPo` 为小贷分片表
- 通过 `merchPayMulEntityDataShardingTableService` 实现数据路由

---

## 数据访问

### 读写分离

```
主库 payment (master) ← 写操作
从库 paymentSlave (slave) ← 读操作
另有 datahub 库 ← DataHub 数据
```

**路由策略**：
- 写操作 → 主库
- 读操作 → 从库
- 事务内 → 主库

数据库凭据通过 VAULT 模式管理。

### 缓存策略

- Redis 用于分布式锁（distributed-lock-redis-starter）
- Redis 用于签约记录缓存、渠道路由缓存
- 使用 `@AppConf` 配置项控制缓存相关灰度开关（如 `SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID`）

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。

**对外暴露 FeignClient**（17 个）：

| FeignClient | 用途 |
|-------------|------|
| PaymentFeignClient | 支付核心接口（代扣、代付、退款、查询） |
| PaymentDeprecatedFeignClient | 已废弃接口（兼容保留） |
| ValidationFeignClient | 绑卡验卡接口 |
| ThirdAppPayFeignClient | APP 支付接口 |
| PaymentMgrFeignClient | 管理接口 |
| AccountFeignClient | 账户管理接口 |
| MerchantConfigFeignClient | 商户号配置接口 |
| PayChannelConfigFeignClient | 支付渠道配置 |
| BizCodeConfigFeignClient | 业务码配置 |
| CreditCardRepayFeignClient | 信用卡还款 |
| CorporatePayFeignClient | 对公代付 |
| CbsFeignClient | CBS 银行服务 |
| 其他... | 数据抓取、通用接口等 |

### 消息队列

通过公司 rabbitmq-starter 使用 RabbitMQ，主要用于：
- 支付结果异步通知
- 交易日志异步写入
- 对账数据同步

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 支付防重复提交 | 分布式锁 | distributed-lock-redis-starter |
| BPM 并发控制 | 状态检查 | 同一商户号不允许并发 BPM 流程 |
| 渠道调用 | 超时控制 | 各渠道独立超时配置 |

### 数据库优化

> 通用数据库优化规则见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- 核心表 payment_trans（3.75 亿行）通过多主体分片降低单表压力
- 交易流水 trans_log 通过分片表（trans_log_xd）分离小贷数据
- 历史数据通过 datapurge 组件定期清理

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略
