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
lendengine-parent
├── lendengine               # 主应用模块（Spring Boot 启动入口）
├── lendengine-common        # 共享领域对象（BO/DTO/枚举/常量）
├── lendengine-feignclient   # 对外暴露的 Feign 接口
├── lendengine-client        # 外部服务调用委托层
├── lendengine-rpc           # RPC 服务接口层
├── lendengine-commonservice # 共享业务服务
├── lendengine-lendfront     # 借款前置（废弃下线中）
├── lendfacade               # 门面层（废弃下线中）
├── lendfacade-common        # 门面公共模块（废弃下线中）
└── lendfacade-feignclient   # 门面 Feign 接口（废弃下线中）
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| lendengine | 主服务，包含所有业务逻辑、Controller、Service、DAO、MQ 消费者/生产者 | 依赖 common、client、commonservice |
| lendengine-common | 共享 BO、请求/响应 DTO、常量、枚举、工具类 | 无内部依赖 |
| lendengine-feignclient | 对外暴露 Feign 接口（`LendFeignClient`、`LendViewFeignClient` 等） | 依赖 common |
| lendengine-client | 外部服务调用委托（`LoanDelegator`、`CouponDelegator` 等），封装 Feign 客户端 | 依赖 common 及外部 feignclient |
| lendengine-rpc | HTTP-based RPC 包装器（`LendRpc`、`LendEngineFunctionRpc`） | 依赖 feignclient |
| lendengine-commonservice | 通用业务服务（`LendSourceService`、`LoanMapService`、`ProductConfigService`） | 依赖 common |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| Mapper 包名 | `mapper/` 统一 | `mapper/`、`ldmapper/`、`tidbmapper/` 三套 | 多数据源（主库、hbloandeal 遗留库、TiDB） |
| 业务逻辑组织 | 按 DDD 领域划分 | 按业务流程划分（`lend/`、`lendapply/`、`loantrial/`） | 历史演进，以流程为核心组织代码 |
| 外部调用 | Manager 层封装 | Delegator 模式（`lendengine-client`） + SafetyRpc 安全封装 | 独立模块封装外部调用，便于 Mock 测试 |
| BizFlow 流程 | 无 | `lendapply/bizflow/` 流程编排 | 使用公司 BizFlow 引擎驱动借款提交流程 |

### 主模块包结构（`cn.caijiajia.lendengine`）

```
cn.caijiajia.lendengine
├── aspect/                   # AOP 切面（分布式锁）
├── base/                     # 基础设施（BizFlow 配置、ModelMapper）
├── bo/                       # 业务对象
├── configuration/            # Spring 配置类
├── constant/                 # 常量定义
├── consumer/                 # RabbitMQ 消费者
├── controller/               # REST 控制器（11 个）
├── domain/                   # 数据库实体（MyBatis）
├── form/                     # 表单对象
├── mapper/                   # 主库 MyBatis Mapper
├── ldmapper/                 # hbloandeal 历史库 Mapper
├── tidbmapper/               # TiDB Mapper
├── producer/                 # MQ 生产者（RabbitMQ + Kafka）
├── rpcservice/               # 内部 RPC 服务封装
├── safetyrpc/                # 安全 RPC 封装（含降级兜底）
├── service/                  # 核心业务服务层
│   ├── lend/                 # 借贷核心（撮合 v4、路由 v3、轻资产）
│   ├── loantrial/            # 试算核心
│   ├── lendapply/            # 借款申请处理
│   ├── coupon/               # 优惠券
│   ├── equity/               # 权益
│   ├── job/                  # 定时任务（23 个 Job）
│   ├── prelend/              # 预借款
│   ├── lendmgr/              # 借款管理（运营后台）
│   ├── lendrecord/           # 借款记录
│   ├── impl/                 # Service 实现（含试算 Resolver）
│   └── ...                   # 其他子领域
├── lendapply/                # 借款申请模块
│   ├── bizflow/              # BizFlow 流程节点定义
│   │   ├── process/commit/   # 提交流程节点
│   │   └── dto/              # 流程输入/输出 DTO
│   ├── repository/           # 数据仓储
│   └── service/              # 申请服务
├── util/                     # 工具类
└── verify/                   # 校验逻辑
```

---

## 核心模块说明

### lendengine（主应用）

**职责**：Spring Boot 主应用，包含所有业务逻辑

**关键类**：
- `Application` - 启动入口，排除 JPA 自动配置，启用 Eureka 服务发现
- `LendController` / `LendV3Controller` - 借款核心接口（试算、确认）
- `LendMatchV2Service` - 撮合服务（v4 版本）
- `LendRouteV3Service` - 重资产路由
- `LightLendRouteService` - 轻资产路由
- `LoanCoreTrialService` - 试算核心
- `HeavyTrialV2Resolver` / `LightTrialV2Resolver` - 重/轻资产试算解析器
- `LendApplyCommitServiceImpl` - 借款提交核心实现
- `LendengineConsumer` - MQ 消费者（15 个队列）

**对外接口**：
- REST API（11 个 Controller）
- RabbitMQ 消费者（15 个队列）
- Kafka 生产者（费用日志）

### lendengine-common

**职责**：跨模块共享的数据对象和工具

**关键类**：
- `bo/` - 业务对象（如 `LendRecordBO`、`LendApplyBO`）
- `req/` / `resp/` - 请求/响应 DTO
- `LEFunSwitchCode` - 功能开关枚举
- `LEGraySwitchUtil` - 灰度开关工具类

### lendengine-client

**职责**：通过 Delegator 模式封装外部 Feign 客户端调用

**关键类**：
- `LoanDelegator` - loan 贷款服务委托
- `FeeCalculatorDelegator` - feecalculator 算费服务委托
- `CouponDelegator` - coupon 优惠券服务委托
- `UserDelegator` - user 用户服务委托
- `AntiFraudFeignClientDelegator` - riskbizcore 反欺诈委托

### lendengine-feignclient

**职责**：对外暴露的 Feign 接口定义

**关键类**：
- `LendFeignClient` - 借款核心接口（path: `/lendengine/lend`）
- `LendViewFeignClient` - 订单查询接口（path: `/lendengine/orderview`）
- `LECouponFeignClient` - 优惠券接口（path: `/lendengine/coupon`）
- `LendEngineRouteFeignClient` - 路由接口
- `LendEngineFunctionFeignClient` - 功能接口
- `LendEnginePreLoanFeignClient` - 预借款接口

---

## 依赖关系图

```mermaid
graph TB
    subgraph 对外暴露
        FeignClient[lendengine-feignclient]
        RPC[lendengine-rpc]
    end

    subgraph 核心应用
        Main[lendengine<br/>主应用]
    end

    subgraph 公共层
        Common[lendengine-common]
        CommonSvc[lendengine-commonservice]
        Client[lendengine-client]
    end

    subgraph 外部服务
        Loan[loan]
        FeeCalc[feecalculator]
        FundCfg[fundconfig]
        RealRisk[realrisk]
        Card[card]
        Coupon[coupon]
        Others[...]
    end

    Main --> Common
    Main --> CommonSvc
    Main --> Client
    FeignClient --> Common
    RPC --> FeignClient
    CommonSvc --> Common
    Client --> Common

    Client --> Loan
    Client --> FeeCalc
    Client --> FundCfg
    Client --> RealRisk
    Client --> Card
    Client --> Coupon
    Client --> Others
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **按业务流程组织**：核心逻辑按 撮合(`lend/v4`)→路由(`lend/v3`)→试算(`loantrial`)→提交(`lendapply`) 四大流程划分
- **Delegator 模式**：所有外部 Feign 调用通过 `lendengine-client` 模块的 Delegator 封装，主应用不直接持有外部 FeignClient
- **SafetyRpc 封装**：高频外部调用通过 `safetyrpc/` 包二次封装，内置降级兜底逻辑
- **BizFlow 流程节点**：借款提交/路由通过 BizFlow 流程引擎编排，每个节点为独立的 Service 类
- **v3/v4 版本共存**：路由使用 v3 版本，撮合使用 v4 版本，属于历史迭代产物

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格
