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
        REST_API[REST API<br/>channelcore-controller<br/>小贷渠道]
        API_ENTRY[配置驱动 API<br/>channelcore-api<br/>网关入口]
        MQ_IN[MQ Consumer<br/>RepayEngine/TradeEngine/12+Consumer]
    end

    subgraph 渠道适配层
        DIFF[渠道差异化<br/>channelcore-difference]
        CFG[参数转换/加解密/签名<br/>channelcore-config]
        OAPI[OpenAPI 接入<br/>channelcore-openapi]
    end

    subgraph 业务层
        SVC[业务 Service<br/>channelcore-service]
        CMP[业务组件<br/>channelcore-components]
        BIZFLOW[BizFlow 编排]
    end

    subgraph 集成层
        INT[Delegator 封装<br/>channelcore-integration]
    end

    subgraph 数据层
        REPO[JPA Repository<br/>channelcore-repository]
        DAL[MyBatis DAO<br/>channelcore-dal]
    end

    subgraph 外部依赖
        DB[(MySQL<br/>channelcore)]
        REDIS[(Redis)]
        RABBIT[RabbitMQ]
        EXT[17+ 外部系统]
    end

    REST_API --> DIFF
    REST_API --> SVC
    API_ENTRY --> CFG
    MQ_IN --> SVC

    DIFF --> SVC
    OAPI --> SVC
    CFG --> SVC

    SVC --> CMP
    SVC --> INT
    SVC --> BIZFLOW
    CMP --> INT
    CMP --> REPO
    CMP --> DAL

    INT --> EXT
    REPO --> DB
    DAL --> DB
    SVC -.-> REDIS
    SVC -.-> RABBIT
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 | 选型理由 |
|------|------|------|---------|
| **Spring Boot** | 继承 springboot-parent 1.0.0.RELEASE | 应用框架 | 公司统一基座 |
| **MyBatis** | 继承父 POM | ORM 框架（旧架构） | 复杂查询灵活 |
| **JPA/Hibernate** | 继承父 POM | ORM 框架（新架构） | CRUD 简洁 |
| **Spring Cloud Feign** | 继承父 POM | HTTP 客户端 | 服务间调用标准 |
| **MapStruct** | 1.5.2.Final | 对象转换 | 编译期转换，性能优 |
| **Freemarker** | 2.3.31 | 模板引擎 | 渠道报文模板渲染 |
| **pipeline4boot** | 内部组件 | 流水线编排 | 业务流程编排 |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库（channelcore 库） | 连接池配置，慢 SQL 阈值 1000ms |
| **Redis** | 缓存、分布式锁 | RedisClientService 封装 |
| **RabbitMQ** | 异步消息（授信/借款/还款结果通知） | applicationContext-rabbitmq.xml 配置 |

### 工具库

| 库 | 版本 | 用途 |
|------|------|------|
| **hutool-all** | 5.8.27 | 通用工具集 |
| **ModelMapper** | 1.1.0 | 对象映射（旧代码） |
| **Dozer** | 5.5.1 | 对象映射（旧代码） |
| **iTextPDF** | 5.4.3 | PDF 生成 |
| **Apache PDFBox** | 2.0.28 | PDF 处理 |
| **EasyExcel** | 3.2.1 | Excel 处理 |
| **Bouncy Castle** | 1.66 | 加密算法 |
| **Guava Retrying** | 2.0.0 | 重试机制 |
| **Joda-Time** | 2.12.5 | 日期处理 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Components/BizFlow → Integration/Repository**

- **Controller**：接口入口，渠道请求接收、参数校验
- **Service**：核心业务逻辑，编排 BizFlow、调用 Integration
- **Components**：可复用业务组件，数据转换、业务编排节点
- **Integration**：外部系统调用封装（Delegator 模式）
- **Repository/DAL**：数据访问（双 ORM）

### 2. 策略模式（渠道差异化）

系统核心架构模式是**策略模式**：通过 channelcore-difference 模块，每个渠道实现自己的 Controller 和 Service，统一调用通用 Service 层。渠道差异化体现在：

- 请求/响应数据结构不同
- 加解密方式不同（RSA+AES、MD5+AES 等）
- 签名验签方式不同（RSA、MD5 等）
- 字段映射规则不同
- 部分业务流程节点差异

### 3. BizFlow 编排

核心业务流程通过 BizFlow 组件编排，关键特征：

- **执行模式**：串行执行（`bizflow.exec.mode=serial`）
- **入口方法**：`bizFlowService.runBizFlowV5()` 启动流程，`callBackBizFlowV2()` 回调恢复
- **流程暂停/恢复**：支持在验证码节点暂停，用户提交验证码后恢复
- **Key 映射**：通过 `channel_biz_flow_key_mapping` 配置渠道对应的流程 Key
- **使用场景**：授信申请、借款提交、还款提交、绑卡申请、撞库、结清证明查询

### 4. 模板方法模式（旧架构）

channelcore-api 模块（新架构，网关入口）使用模板方法模式：

- `ChannelApiTemplateService` 定义统一 API 处理流程
- `IApiHandler` 接口由各 Handler 实现
- 通过配置（参数映射、加解密配置）驱动，而非代码驱动

---

## 数据访问

### 双 ORM 模式

| ORM | 使用模块 | 适用场景 |
|-----|---------|---------|
| JPA | channelcore-repository | 新架构，简单 CRUD 操作 |
| MyBatis | channelcore-dal、channelcore-api | 旧架构，复杂查询 |

### 缓存策略

- 通过 `RedisClientService` 统一管理 Redis 缓存
- 分布式锁用于防并发：授信申请、借款提交、还款提交、绑卡等场景
- 锁 Key 格式：`{业务前缀}:{channel}:{serialNo}`

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。以下仅列出本系统的 Feign 调用概况。

本系统通过 Integration 层的 Delegator 模式封装 17+ 外部系统调用，主要调用系统见 [系统概览 - 依赖的上游系统](overview.md#依赖的上游系统)。

### 消息队列

> 部门标准 RabbitMQ 实现模式见 [系统集成模式](architecture/integration-patterns.md)。

**生产消息**：
- 授信结果通知渠道方
- 借款结果通知渠道方
- 还款结果通知渠道方

**消费消息**（channelcore-api 模块，12+ Consumer）：

| Consumer | 消费内容 |
|----------|---------|
| CreditResultConsumer | 授信结果 |
| LendResultConsumer | 借款/审批结果 |
| RepayResultConsumer | 还款结果 |
| RiskAdjustConsumer | 风控调整通知 |
| RiskAccountExpireConsumer | 风控账户过期 |
| RiskAccountCreditLimitChangeConsumer | 额度变更 |
| RiskAccountBlockCodeChangeConsumer | 管制码变更 |
| GuaranteeRiskAuditConsumer | 担保风控审批结果 |
| GuaranteeRiskAccountCreditLimitChangeConsumer | 担保额度变更 |
| GuaranteeRiskAccountPricingChangeConsumer | 担保定价变更 |
| UserClosedConsumer | 用户销户通知 |
| RightInfoChangeConsumer | 权益信息变更 |

**消费消息**（channelcore-controller 模块）：

| Consumer | 消费内容 |
|----------|---------|
| RepayEngineConsumer | 还款引擎结果 |
| TradeEngineConsumer | 交易引擎结果 |

### 流程编排

BizFlow 编排在以下业务场景中使用：

| 业务场景 | BizFlow Key 配置 | 典型节点 |
|---------|-----------------|---------|
| 绑卡 | channel_biz_flow_key_mapping | 验证 → 发起 → 验证码暂停 → 确认 |
| 还款 | channel_biz_flow_key_mapping | 试算 → 校验 → 绑卡 → 提交 |
| 借款 | channel_biz_flow_key_mapping | 试算 → 校验 → 绑卡 → 申请 → 保存 |
| 授信 | channel_biz_flow_key_mapping | 准入 → 影像 → 提交 |
| 撞库 | channelcore_bizflow_key_mapping | 准入规则校验 |
| 结清证明 | channelcore_bizflow_key_mapping | 查询流程 |

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 授信申请防重 | 分布式锁 | `CREDIT_APPLY_LOCK_KEY:{channel}:{applySerial}` |
| 借款提交防重 | 分布式锁 | `LEND_SUBMIT_LOCK_KEY:{channel}:{lendSerial}` |
| 还款提交防重 | 分布式锁 | `repay_submit:{channel}:{loanId}` |
| 绑卡防重 | 分布式锁 | `{channel}:{channelBindCardSerial}` |
| 结清证明防重 | 分布式锁 | `{channel}:{channelLoanId}` |
| 异步消息处理 | MQ 消费者 | RabbitMQ Consumer |

### 数据库优化

> 通用数据库优化规则见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- 慢 SQL 阈值设置为 1000ms
- MyBatis 和 JPA 双 ORM 根据场景选择，复杂查询用 MyBatis，简单 CRUD 用 JPA

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略