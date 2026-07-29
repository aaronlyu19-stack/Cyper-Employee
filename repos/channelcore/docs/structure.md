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
channelcore
├── channelcore-web              # 旧架构 API 服务启动模块（channelcore 服务）
├── channelcore-controller       # 小贷渠道 API 服务启动模块（xdchannelcore 服务）
├── channelcore-api-controller   # 中禾信渠道服务启动模块（zhxchannelcore ��务）
├── channelcore-api              # 新架构核心业务（网关入口，配置驱动 API 接入）
├── channelcore-service          # 新架构业务逻辑层
├── channelcore-components       # 业务组件（BizFlow、转换器、集成）
├── channelcore-config           # 渠道配置与参数转换
├── channelcore-openapi          # OpenAPI 接入模块
├── channelcore-integration      # 外部系统集成（Feign 封装）
├── channelcore-repository       # 数据仓储层（JPA Entity + MyBatis Mapper）
├── channelcore-dal              # 数据访问层（旧架构 MyBatis Model）
├── channelcore-common           # 公共 DTO/VO/枚举
├── channelcore-feignclient      # 对外暴露的 FeignClient 接口
├── channelcore-utilities        # 工具类
├── channelcore-difference       # 渠道差异化实现（16+ 渠道子模块）
├── channelcore-default          # 默认实现
└── channelcore-test             # 测试模块
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| channelcore-web | 旧架构 API 服务启动，还贷渠道前置 | controller, service, components, config |
| channelcore-controller | 小贷渠道 xdchannelcore 服务启动，面向小贷渠道方的 REST API | service, components, difference |
| channelcore-api-controller | 中禾信渠道 zhxchannelcore 服务启动 | channelcore-api |
| channelcore-api | 新架构核心业务，网关入口，配置驱动的通用 API 处理 | common, integration, dal |
| channelcore-service | 新架构业务逻辑，授信/借款/还款/绑卡等核心服务 | components, integration, repository |
| channelcore-components | 业务组件，BizFlow 编排、数据转换器、集成适配 | integration, repository, common |
| channelcore-config | 渠道参数转换、加解密、签名验签、字段映射 | common |
| channelcore-openapi | OpenAPI 标准接入，NWD 等渠道 | config, service |
| channelcore-integration | 外部系统 Feign 调用封装（17+ 系统） | common |
| channelcore-repository | JPA Entity 定义 + MyBatis Mapper | common |
| channelcore-dal | 旧架构 MyBatis 数据模型和 DAO | common |
| channelcore-common | 公共 DTO、VO、枚举、常量 | 无 |
| channelcore-feignclient | 对外暴露的 Feign 接口供其他系统调用 | common |
| channelcore-utilities | 工具类（加密、日期、字符串等） | 无 |
| channelcore-difference | 渠道差异化实现，每个渠道一个子模块 | service, config, common |
| channelcore-default | 默认实现 | service |
| channelcore-test | 测试基类和测试工具 | 无 |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 新旧架构并存 | 单一模块分层 | channelcore-api（新架构，网关入口）+ channelcore-web（旧架构）并存 | 历史演进，新架构配置驱动网关入口，旧架构还贷渠道前置 |
| 双 ORM 模式 | 单一 ORM | JPA（channelcore-repository）+ MyBatis（channelcore-dal）并存 | 旧模块用 MyBatis，新模块用 JPA |
| 渠道差异化模块 | 无 | channelcore-difference 下 16+ 子模块 | 每个渠道有独立的请求/响应适配逻辑 |
| 多服务入口 | 单一 Application | 3 个 Application 类（web/controller/api-controller） | channelcore（旧架构）、xdchannelcore（小贷渠道）、zhxchannelcore（中禾信渠道）独立服务部署 |

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#1-分层架构)

---

## 核心模块说明

### channelcore-controller（xdchannelcore 小贷渠道服务）

**职责**：面向小贷渠道方的 REST API 入口，处理授信、借款、还款、绑卡等渠道请求

**关键类**：
- `CreditController` - 授信相关接口（申请、查询、额度）
- `LendController` - 借款相关接口（校验、试算、提交、查询）
- `RepayController` - 还款相关接口（计划、试算、提交、查询）
- `LoanController` - 贷款查询接口
- `UserController` - 用户信息接口
- `LimitController` - 额度查询接口
- `FileController` - 文件上传/处理接口
- `XdFeatureController` - 功能特性/灰度开关

**MQ 消费者**：
- `RepayEngineConsumer` - 还款引擎消息消费
- `TradeEngineConsumer` - 交易引擎消息消费

**定时任务**：
- `DataMigrateJob` - 数据迁移任务
- `SyncFileRequestJob` - 文件同步任务
- `HBFilePushJob` - 文件推送任务

---

### channelcore-service（新架构业务层）

**职责**：核心业务逻辑实现，包含授信、借款、还款、绑卡、撞库、协议、结清证明等全部业务场景

**关键服务域**：
- `credit/` - 授信申请、查询、额度查询
- `lend/` - 借款校验、试算、提交、查询
- `repay/` - 还款计划、试算、提交、查询
- `card/` - 绑卡申请、确认、查询、解绑
- `access/` - 准入撞库
- `contract/` - 协议查询
- `settlecert/` - 结清证明
- `loan/` - 贷款信息查询
- `user/` - 用户信息管理

---

### channelcore-api（新架构核心，网关入口）

**职责**：新架构核心业务，配置驱动的通用 API 网关入口，通过模板方法 + 配置实现渠道 API 的统一处理

**关键类**：
- `APIController` - 统一 API 入口
- `ChannelApiTemplateService` - API 处理模板方法
- `IApiHandler` - API 处理器接口
- 12 个 MQ Consumer 处理异步消息

---

### channelcore-difference（渠道差异化）

**职责**：16 个渠道的差异化实现，每个渠道包含独立的 Controller、Service 和数据转换逻辑

**子模块**：

| 子模块 | 渠道 | 说明 |
|--------|------|------|
| channelcore-aqy | 安钱云 | 银行渠道 |
| channelcore-bairong | 百融 | 风控合作方 |
| channelcore-didi | 滴滴 | 出行平台渠道 |
| channelcore-eleme | 饿了么 | 外卖平台渠道 |
| channelcore-fql | 分期乐 | 分期平台渠道 |
| channelcore-hello | HELLO | 内部/测试渠道 |
| channelcore-jingdong | 京东 | 电商平台渠道 |
| channelcore-liantong | 联通 | 运营商渠道 |
| channelcore-ppd | PPD | P2P 平台渠道 |
| channelcore-skzx | 商科中心 | 商业合作渠道 |
| channelcore-tcfq | 腾讯分期 | 腾讯分期渠道 |
| channelcore-tckj | 腾讯科技 | 腾讯科技渠道 |
| channelcore-vivo | Vivo | 手机厂商渠道 |
| channelcore-yqg | 易钱贵 | 金融平台渠道 |
| channelcore-yzf | 一掌付 | 支付平台渠道 |
| channelcore-zhongan | 众安 | 保险平台渠道 |
| channelcore-zhx | 众享 | 融担合作渠道 |

**每个子模块的标准结构**：
```
channelcore-{channel}/
└── src/main/java/.../difference/{channel}/
    ├── controller/     # 渠道特有 Controller
    │   ├── BusinessMainController.java
    │   └── TestController.java
    └── service/        # 渠道特有 Service（请求/响应转换等）
```

---

### channelcore-integration（外部系统集成）

**职责**：封装所有外部系统的 Feign 调用，提供统一的 Delegator 接口

**关键类**：
- `IPaymentDelegator` - 支付服务封装
- `LendengineDelegator` - 借款引擎封装
- `LoanDelegator` - 贷款服务封装
- `IRepayEngineDelegator` - 还款引擎封装
- `IApplyCenterDelegator` - 申请中心封装
- `IRiskDelegator` - 风控服务封装
- `IUserDelegator` - 用户服务封装
- `IContractDelegator` - 合同服务封装
- `CardDelegator` - 银行卡服务封装
- `EtunnelFeignClient` / `TradedeskFeignClient` - 交易通道

---

### channelcore-config（渠道配置）

**职责**：渠道参数转换、加解密、签名验签、字段映射的配置化处理

**关键类**：
- `EncryptDecryptService` - 加解密服务（RSA+AES、MD5+AES）
- `ValidateHandleService` - 参数校验服务
- `ParamsMapService` - 参数映射服务
- `ExceptionHandleService` - 异常处理服务
- `ConfigDegradationService` - 降级配置
- `RsaSignService` / `Md5SignService` - 签名服务
- 各业务 Convertor（LendSubmitConvertor、RepaySubmitConvertor 等）

---

## 依赖关系图

```mermaid
graph TB
    subgraph 服务入口
        WEB[channelcore-web]
        CTL[channelcore-controller]
        API_CTL[channelcore-api-controller]
    end

    subgraph 业务层
        SVC[channelcore-service]
        API[channelcore-api]
        CMP[channelcore-components]
        DIFF[channelcore-difference]
        OAPI[channelcore-openapi]
    end

    subgraph 基础层
        CFG[channelcore-config]
        INT[channelcore-integration]
        REPO[channelcore-repository]
        DAL[channelcore-dal]
        CMN[channelcore-common]
        UTIL[channelcore-utilities]
    end

    subgraph 对外接口
        FC[channelcore-feignclient]
    end

    WEB --> SVC
    WEB --> CMP
    CTL --> SVC
    CTL --> DIFF
    CTL --> CMP
    API_CTL --> API

    SVC --> CMP
    SVC --> INT
    SVC --> REPO
    API --> INT
    API --> DAL
    CMP --> INT
    CMP --> REPO
    DIFF --> SVC
    DIFF --> CFG
    OAPI --> SVC
    OAPI --> CFG

    CFG --> CMN
    INT --> CMN
    REPO --> CMN
    DAL --> CMN
    FC --> CMN
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **新旧架构分离**：新渠道接入在 channelcore-api（网关入口）+ channelcore-service 开发；旧架构维护在 channelcore-web
- **渠道差异化隔离**：每个渠道的差异化逻辑必须在 channelcore-difference 对应子模块中实现，不得污染通用逻辑
- **Delegator 模式**：所有外部系统调用必须通过 channelcore-integration 中的 Delegator 接口，不得在 Service 层直接调用 FeignClient
- **BizFlow 编排**：核心业务流程通过 BizFlow 编排，不在 Service 层硬编码流程逻辑

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格