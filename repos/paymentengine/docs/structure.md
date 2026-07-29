# 系统结构

> **维度 2.2**：模块划分、包结构、代码组织
>
> **本文档职责**：描述"代码在哪"——模块目录、包层级、依赖关系
>
> **不在本文档范围**：架构模式和调用链 → `technical-architecture.md`；编码规范 → `coding-baseline.md`

---

## 模块划分

### 整体架构

```
paymentengine
├── paymentengine/              # 主启动模块（Controller、Consumer、Application）
├── paymentengine-client/       # 外部 Feign 客户端（调用其他系统）
├── paymentengine-common/       # 公共模块（枚举、常量、配置、DTO）
├── paymentengine-domain/       # 领域模块（BO、Context、BizFlow、BizMeta）
├── paymentengine-feignclient/  # 内部 Feign 客户端（暴露给其他系统调用）
├── paymentengine-repository/   # 数据访问层（MyBatis Mapper、Repository DTO）
├── paymentengine-service/      # 服务层（Service 实现、Resolver、Job）
└── paymentengine-util/         # 工具模块（ModelMapper 配置等）
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| paymentengine | 主启动模块，包含 Controller、Consumer、Spring Boot Application | 依赖 service、common |
| paymentengine-client | 封装对外部系统的 Feign 调用（payment、pointcore、accountbalance 等） | 依赖 common |
| paymentengine-common | 枚举定义、常量、@AppConf 配置类、请求/响应 DTO | 无内部依赖 |
| paymentengine-domain | 业务对象（BO）、上下文（Context）、业务流定义（BizFlow/BizMeta） | 依赖 common |
| paymentengine-feignclient | 对外暴露的 Feign 接口定义，供其他系统调用 | 依赖 common |
| paymentengine-repository | MyBatis Mapper 接口、Repository DTO、数据访问实现 | 依赖 common |
| paymentengine-service | 核心业务逻辑、Service 实现、定时 Job、流程编排 | 依赖 client、domain、repository、common |
| paymentengine-util | 通用工具类，ModelMapper 配置 | 无内部依赖 |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 外部 Feign 调用 | 放在 client 模块 | 独立 paymentengine-client 模块，采用 Delegate 模式封装 | 对外部系统调用做了一层防腐封装 |
| 领域模型 | 放在 domain 包下 | 独立 paymentengine-domain 模块，包含 BizFlow/BizMeta | 支持新老业务流双通道编排 |
| 数据访问 | JPA + MyBatis 双 ORM | 仅使用 MyBatis | 系统以查询和流水记录为主，MyBatis 更灵活 |

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#架构模式)

---

## 核心模块说明

### paymentengine（主模块）

**职责**：应用启动入口，包含所有 Controller 和 MQ Consumer

**关键类**：
- `Application` - Spring Boot 启动类，`@EnableDiscoveryClient`，`@ImportResource("classpath:applicationContext.xml")`
- `BindCardController` - 绑卡操作入口（申请、确认、默认卡、静默绑卡）
- `OneClickBindCardController` - 一键绑卡入口
- `UnBindCardController` - 解绑卡入口
- `CardDataController` - 卡数据查询入口
- `BankDataController` - 银行数据查询入口
- `PayController` - 支付操作入口
- `PaymentCoreController` - 支付核心入口
- `BanlanceController` - 溢缴款操作入口
- `DepositController` - 对公打款入口
- `ContractController` - 协议管理入口
- `SignContractController` - 签约协议入口
- `ChannelResultController` - 渠道结果查询入口（已废弃）
- `BindCreditCardController` - 信用卡绑卡入口
- `CardManageController` - 卡管理入口
- `PaymentEngineConsumer` - MQ 消费者（支付通知、绑卡结果）

**对外接口**：
- 所有 REST API 通过 Controller 暴露

### paymentengine-service（服务层）

**职责**：核心业务逻辑实现

**关键类**：
- `BindCardServiceImpl` - 绑卡业务逻辑
- `OneClickBindCardServiceImpl` - 一键绑卡业务逻辑
- `UnBindCardServiceImpl` - 解绑卡业务逻辑
- `CardDataServiceImpl` - 卡数据查询逻辑
- `PayServiceImpl` - 支付业务逻辑
- `PaymentCoreService` - 支付核心逻辑
- `DepositServiceImpl` - 对公打款逻辑
- `ContractServiceImpl` - 协议管理逻辑
- `BanlanceServiceImpl` - 溢缴款逻辑
- `ChannelResultServiceImpl` - 渠道结果查询逻辑
- `BizFlowNewTask` - 新业务流编排（BizSystemTriggerService）
- `BizTask` - 老业务流编排（BizFlowClient）

**定时 Job**：
- `ReSetCardFeatureUidJob` - 重设卡特征 UID 的定时任务
- `PayResultQueryJob` - 支付结果查询定时任务
- `ContractResultQueryJob` - 协议结果查询定时任务

### paymentengine-client（外部调用）

**职责**：封装对外部系统的 Feign 调用

**关键类**：
- `PaymentFeignDelegate` - 调用 payment 支付服务
- `PointCoreFeignDelegate` - 调用 pointcore 积分服务
- `AccountBalanceFeignDelegator` - 调用 accountbalance 账务系统
- `AccountSettlementFeignDelegate` - 调用 accountsettlement 结算系统
- `AccountingFeignDelegator` - 调用 accounting 记账系统
- `RaiseCreditFeignClient` - 调用 raisecredit 提额系统
- `PersonasClient` - 调用 personas 用户画像

### paymentengine-common（公共模块）

**职责**：枚举、常量、配置、DTO

**关键类**：
- `PaymentengineConfigs` - @AppConf 配置中心（30+ 配置项）
- `PaymentEngineConfigFunctions` - 配置工具函数（灰度、流程切换等）
- `FundConfigCenter` - 资金配置查询中心
- `DepositAccountInfoConfig` - 对公打款账户配置
- 枚举类：`PayResultEnum`、`TransTypeEnum`、`ContractStatusEnum`、`SceneCodeEnum` 等

### paymentengine-domain（领域模块）

**职责**：业务对象和上下文定义

**关键类**：
- `PayTradeBo` - 支付交易业务对象
- `DepositTradeBo` - 对公打款业务对象
- `CardTrans` - 卡交易业务对象
- `ContractTrans` - 协议交易业务对象
- `BindCardApplyContext` / `BindCardConfirmContext` - 绑卡上下文
- `NoCodeBindCardContext` - 静默绑卡上下文
- `BindDefaultCardContext` - 默认卡上下文

---

## 依赖关系图

```mermaid
graph TB
    subgraph 主模块
        App[paymentengine<br/>Controller + Consumer]
    end

    subgraph 业务层
        Svc[paymentengine-service<br/>Service + Job]
        Dom[paymentengine-domain<br/>BO + Context]
    end

    subgraph 基础设施层
        Client[paymentengine-client<br/>External Feign]
        Repo[paymentengine-repository<br/>MyBatis Mapper]
    end

    subgraph 公共层
        Common[paymentengine-common<br/>Enum + Config + DTO]
        Util[paymentengine-util<br/>工具类]
    end

    subgraph 对外暴露
        Feign[paymentengine-feignclient<br/>Internal Feign API]
    end

    App --> Svc
    App --> Common
    Svc --> Client
    Svc --> Dom
    Svc --> Repo
    Svc --> Common
    Client --> Common
    Dom --> Common
    Repo --> Common
    Feign --> Common

    Client -->|Feign| External[外部系统<br/>payment/pointcore/...]
    Repo -->|MyBatis| DB[(MySQL)]
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- 外部 Feign 调用统一通过 paymentengine-client 模块的 Delegate/Delegator 类封装，不在 Service 中直接使用外部 FeignClient
- 新老业务流双通道通过 `configFunctions.checkNewBizFlowByUid()` 按 UID 灰度切换
- MQ 配置使用 XML（applicationContext.xml），不使用注解方式

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格
