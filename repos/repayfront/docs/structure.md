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
repayfront-parent/
├── repayfront/               # 主应用模块（Controller、Consumer、启动类）
├── repayfront-common/        # 公共DTO、常量、枚举、请��/响应对象
├── repayfront-feignclient/   # 对外Feign接口定义（供下游消费方调用）
├── repayfront-util/          # 基础设施层（Repository、MyBatis、中间件封装、外部Client）
├── repayfront-service/       # 还款校验/置灰/规则配置 业务逻辑
└── repayfront-audit/         # 提前结清审核 业务逻辑
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| repayfront | 应用入口：Controller 接收请求、Consumer 消费MQ消息、Application 启动类 | repayfront-audit, repayfront-service |
| repayfront-common | 对外契约：请求/响应 DTO、枚举、常量、VO，被所有模块共享 | 无内部依赖 |
| repayfront-feignclient | 对外 Feign 接口定义，供收银台、还款引擎等下游系统通过 Feign 调用 | repayfront-common |
| repayfront-util | 基础设施：Repository 层、MyBatis Mapper、外部系统 Client/Delegator、中间件封装（BizFlow/BPM/MQ/分布式锁/序列号）、配置收集 | repayfront-common, repayfront-feignclient |
| repayfront-service | 还款校验、还款置灰、还款规则配置等核心业务逻辑，包含 BizFlow Predicate 校验链 | repayfront-util |
| repayfront-audit | 提前结清审核业务逻辑：预审、正式审核、BPM审批、审核策略管理、预审规则管理 | repayfront-util, repayfront-service |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 外部调用封装位置 | service 模块内 client 包 | repayfront-util 模块 client 包 + repayfront-service 模块 client 包 | 外部 Client 分布在两个模块：util 中放 Delegator（直接包装 Feign SDK），service 中放业务级 Client（加业务逻辑） |
| 业务逻辑拆分 | 单 service 模块 | repayfront-service + repayfront-audit 两个模块 | 审核业务独立性强，单独拆分为 audit 模块 |
| 中间件封装 | 无标准约定 | repayfront-util/middleware/ 下按中间件类型分包 | 统一封装 BizFlow、BPM、MQ、分布式锁、序列号等中间件调用 |
| 校验逻辑组织 | 无标准约定 | repayfront-service/service/predicates/ 下按场景分包 | 基于 BizFlow 的 Predicate 模式，按校验场景（check/clear/multi/single/status）分包 |

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#1-分层架构)

---

## 核心模块说明

### repayfront（主应用模块）

**职责**：应用启动入口、HTTP 请求接收、MQ 消息消费

**关键类**：
- `Application` - Spring Boot 启动类，扫描 `cn.caijiajia` 和 `cn.sunline` 包
- `RepayFrontController` - 还款校验、还款置灰、还款规则配置等核心接口
- `RepayAuditController` - 提前结清审核预提交、提交、结果查询、白名单管理
- `RepayPolicyController` - 审核策略管理（CRUD）
- `PreAuditPolicyController` - 预审规则管理（列表、批量更新）
- `FeatureController` - 特征查询接口
- `RepayAuditSubmitConsumer` - BPM 还款审核审批结果 MQ 消费者
- `AuditPolicyUpdateConsumer` - BPM 审核策略变更审批结果 MQ 消费者

**对外接口**：
- `RepayFrontFeignClient` - 还款校验/置灰/规则配置 Feign 接口
- `RepayAuditFeignClient` - 提前结清审核 Feign 接口
- `PreAuditPolicyFeignClient` - 预审规则管理 Feign 接口
- `FeatureFeignClient` - 特征查询 Feign 接口

---

### repayfront-common（公共契约模块）

**职责**：定义系统对外/对内的请求响应对象、枚举、常量、VO

**关键类**：
- `constant/` - 业务常量：`BizFlowBizKeyConstant`（BizFlow 业务键）、`SmartCommonSwitch`/`SmartFunSwitchCode`（配置开关编码）、`Constants`
- `enums/` - 枚举：`EarlySettlePageType`（提前结清页面类型）、`RepayGrayCheckMode`（置灰检查模式：MULTI_SETTLE/MULTI_REPAY/SINGLE_REPAY）
- `req/` - 请求对象：`RepaymentCheckReq`、`RepayBillCheckReq`、`RepayOrderGrayReq`、`RepayRuleConfReq`、`RepayToolCheckReq` 等
- `resp/` - 响应对象：`RepaymentCheckResp`、`RepayOrderGrayResp`、`RepayRuleConfResp`、`RepayToolCheckResp` 等
- `req/repayaudit/` - 审核请求：`RepayAuditPreSubmitReq`、`RepayAuditSubmitReq`、`RepayAuditResultReq`
- `resp/repayaudit/` - 审核响应：`RepayAuditPreSubmitResp`、`RepayAuditSubmitResp`、`RepayAuditResultResp`
- `vo/` - 值对象：`ErrorResponseConstants`（错误码）、`RepayOrderVo`、`StagePlanVo`

---

### repayfront-util（基础设施模块）

**职责**：数据访问（Repository + MyBatis）、外部系统调用封装（Client/Delegator）、中间件抽象（BizFlow/BPM/MQ/分布式锁/序列号）、配置收集

**关键类**：

**数据访问层**（`repository/`）：
- `bizmap/` - 白名单管理：`IBizMapRepository` → `BizMapRepositoryImpl` → `BizMapDao`
- `auditpolicy/` - 审核策略管理：`IAuditPolicyRepository` → `AuditPolicyRepositoryImpl` → `AuditPolicyDao`
- `auditrecord/` - 审核记录管理：`IAuditRecordRepository` → `AuditRecordRepositoryImpl` → `AuditRecordService`

**MyBatis 层**（`mysql/`）：
- `domain/` - 实体类：`TAuditPolicy`、`TAuditRecord`（及其 Example 类）
- `mapper/` - Mapper 接口和动态 SQL 支持

**外部系统调用**（`client/`）：
- `delegate/` - Feign SDK 包装：`TradeOrderFeignDelegator`、`LoanFeignDelegator`、`CardFeignDelegator`、`CardEngineFeignDelegator`、`OaPlusFeignClient`
- `AssemblingClient` - 装配引擎配置查询
- `BgProxyClient` - 后台代理
- `LoanSafetyRpc` - 贷款安全 RPC

**中间件封装**（`middleware/`）：
- `bizflow/` - BizFlow 流程编排：`AbstractRepayBizFlowProcess`（基类）、`IRepayBizFlowClient` → `RepayBizFlowClientImpl`
- `bpm/` - BPM 审批：`IBpmClient` → `BpmClientImpl`、`RepayFrontBpmService`
- `mq/producer/` - MQ 消息发送：`IRepayMqProducer` → `RepayMqProducerImpl`、`RepayFrontProducer`
- `mq/consumer/dto/` - MQ 消息 DTO：`RepayAuditBpmResultMsg`
- `distributedlock/` - 分布式锁：`IPaymentDistributedLock` → `PaymentDistributedLockImpl`、幂等工具 `RepayAuditSubmitIdempotentService`、`AuditPolicyUpdateIdempotentService`
- `sequence/` - 序列号生成：`ISequenceNumClient` → `SequenceNumClientImpl`
- `magic/` - Magic 平台查询：`IMagicQuery` → `MagicQueryImpl`
- `tradelog/` - 交易日志：`RepayTradeLogService`

**配置收集**（`configuration/`）：
- `IAccountingConfigGather` → `AccountingConfigGatherImpl` - 账务配置收集
- `IFundConfigGather` → `FundConfigGatherImpl` - 资金配置收集
- `ConfigSmartFunctions` / `ConfigsFunction` - @AppConf 配置开关解析
- `dto/` - 配置 DTO：`BpmConfig`、`DarkPeriodConfig`、`GrayCheckModeConfig`、`RepayRuleSwitchAccountingConfig` 等

---

### repayfront-service（还款业务模块）

**职责**：还款校验、还款置灰、还款规则配置的核心业务逻辑实现

**关键类**：

**核心 Service**：
- `IRepayOrderService` → `RepayOrderServiceImpl` - 订单制/账期制还款校验入口
- `IClearRepayService` → `SingleClearRepayService` / `MultiClearRepayService` - 单笔/多笔结清还款校验
- `IGrayCheckModeService` → `BaseGrayCheckModeService` 及三个实现：`MultiSettleGrayCheckServiceImpl`、`MultiRepayGrayCheckServiceImpl`、`SingleRepayGrayCheckServiceImpl` - 还款置灰检查（按模式）
- `IRepayRuleConfigService` → `RepayRuleConfigServiceImpl` - 还款规则配置查询
- `IRepayRuleService` → `RepayRuleServiceImpl` - 还款规则聚合
- `IRepayToolService` → `RepayToolServiceImpl` - 还款支付工具检查
- `IRepayBizFlowService` → `RepayBizFlowServiceImpl` - BizFlow 流程编排调度
- `IRepayRuleQueryService` → `OnlineLightRepayRuleQueryImpl` / `OnlineHeavyRepayRuleQueryImpl` / `OfflineRepayRuleQueryImpl` - 还款规则查询（按场景）
- `IRepayRuleEvaluationService` → `EarlyRepayEvaluationImpl` - 提前还款规则评估
- `RepayCommonService` - 还款公共服务

**BizFlow Predicate 校验链**（`service/predicates/`）：
- `check/` - 通用校验：`CheckDownGradingPredicate`（降级检查）、`CheckAvailableRepaymentPredicate`（可用性检查）、`CheckStagePlanNoPredicate`（分期方案校验）、`CheckSameFundPartyPredicate`（资金方校验）等
- `status/` - 状态校验：`CheckFundDarkPeriodPredicate`（暗期校验）、`CheckFirstRepayLimitPredicate`（首期限制）等
- `single/` - 单笔还款：`SingleEarlyPredicate`（提前还款）、`SingleExceedPredicate`（逾期还款）、`SingleExpirePredicate`（到期还款）
- `multi/` - 多笔还款：`MultiNoExceedPredicate`、`MultiIncludeExceedPredicate`、`MultiAllExceedPredicate`
- `clear/` - 结清还款：`SingleEarlyClearPredicate`、`SingleExceedClearPredicate`、`MultiNoExceedClearPredicate` 等

**外部 Client（业务级）**：
- `PaymentClient` - 支付引擎
- `LoanCoreClient` / `LoanClient` - 贷款核心
- `FundWallQueryClient` - 资金门面
- `RiskAccountEngineClient` - 管制码引擎
- `ChannelCoreConfigClient` - 渠道核心配置
- `AccountBalanceClient` - 账务余额
- `CouponClient` - 优惠券

**其他**：
- `RepayRuleQueryFactory` - 还款规则查询工厂（按场景选择实现）
- `RepayRuleMapper`（MapStruct）- 还款规则对象映射
- `ThreadPoolConfig` - 线程池配置（grayConfigCheckTaskExecutor）
- `RepayFrontFlowTraceProxy` - 全链路追踪代理

---

### repayfront-audit（审核业务模块）

**职责**：提前结清审核全流程（预审、正式审核、BPM审批、策略管理、预审规则管理）

**关键类**：

**核心 Service**：
- `IRepayAuditService` → `RepayAuditServiceImpl` - 审核预提交、提交、结果查询
- `IMgrAuditPolicyService` → `MgrAuditPolicyServiceImpl` - 审核策略管理（查询/新增/修改/删除）
- `IBpmResultService` → `BpmResultServiceImpl` - BPM 审批结果处理
- `IPreAuditPolicyService` → `PreAuditPolicyServiceImpl` - 预审规则管理（列表/批量更新）

**审核流程核心**（`service/repay/`）：
- `AuditPolicyArrange` - 审核策略编排（选择匹配的策略）
- `RepayAuditPolicyMatcher` - 审核策略匹配器
- `StageOrderInfoCollector` - 分期订单信息收集器
- `process/RepayAuditSubmitBpmSubmitProcess` - 还款审核 BPM 提交流程
- `process/RepayAuditSubmitBpmResultProcess` - 还款审核 BPM 结果处理流程

**策略管理核心**（`service/mgr/`）：
- `builder/AuditPolicyDefinitionBuilder` - 策略定义构建器
- `builder/AuditPolicyRepositoryBuilder` - 策略数据构建器
- `check/AuditPolicyArticleRefresher` - 策略条款刷新
- `check/AuditPolicyArticleUpdateDbChecker` - 策略更新 DB 校验
- `check/AuditPolicySectionOptionChecker` - 策略选项校验
- `process/AuditPolicyUpdateBpmSubmitProcess` - 策略变更 BPM 提交
- `process/AuditPolicyUpdateBpmResultProcess` - 策略变更 BPM 结果处理

**策略定义**（`service/policydefinition/`）：
- `BaseAuditPolicyOptionStore` - 策略选项存储基类
- `optionstore/` - 9 个选项存储实现（资方银行、业务类型、优惠券、客群、提前结清、剩余费用、剩余本金、放款日期、订单分期）
- `constants/` - 策略区段编码和定义常量

**中间件代理**（`service/middlewareproxy/`）：
- `bizflow/RepayBizFlowHelper` - BizFlow 辅助
- `bpm/RepayAuditSubmitBpmDisplayHelper` / `AuditPolicyUpdateBpmDisplayHelper` - BPM 展示辅助
- `producer/RepayAuditMonitorMsgHelper` / `RepayAuditResultMsgHelper` - MQ 消息发送辅助
- `repository/AuditPolicyRepositoryProxy` / `BizMapRepositoryProxy` - 数据访问代理

**枚举/常量**：
- `PreAuditPolicyStatus` - 预审规则状态（ONLINE/OFFLINE）
- `PreAuditPolicyType` - 预审规则类型（FIXED/CUSTOM）
- `PreAuditRuleId` - 预审规则 ID（固定规则枚举）
- `FeatureSubjectDomain` - 特征主题域（UID/STG_ORD_NO）
- `FeatureCalculationRule` - 特征计算规则

---

## 依赖关系图

```mermaid
graph TB
    subgraph 内部模块
        APP[repayfront<br/>主应用]
        AUDIT[repayfront-audit<br/>审核业务]
        SVC[repayfront-service<br/>还款业务]
        UTIL[repayfront-util<br/>基础设施]
        COMMON[repayfront-common<br/>公共契约]
        FEIGN[repayfront-feignclient<br/>Feign接口]
    end

    APP --> AUDIT
    APP --> SVC
    AUDIT --> SVC
    AUDIT --> UTIL
    SVC --> UTIL
    UTIL --> COMMON
    UTIL --> FEIGN
    FEIGN --> COMMON

    subgraph 外部依赖（repayfront-util 引入）
        BIZFLOW[bizflow-client<br/>流程编排]
        REDIS[redis-starter<br/>缓存/分布式锁]
        MQ[rabbitmq-starter<br/>消息队列]
        MYBATIS[mybatis-starter<br/>ORM]
        LOAN_SDK[loan-feignclient<br/>贷款核心SDK]
        TRADE_SDK[tradeorder-common<br/>交易订单SDK]
    end

    UTIL --> BIZFLOW
    UTIL --> REDIS
    UTIL --> MQ
    UTIL --> MYBATIS
    UTIL --> LOAN_SDK
    UTIL --> TRADE_SDK

    subgraph 外部依赖（repayfront-service 引入）
        CHANNEL[channelcoreconfig<br/>渠道配置SDK]
        RISK[riskaccountengine<br/>管制码SDK]
        PAYMENT[payment-feignclient<br/>支付引擎SDK]
        FUND[fundwall-feignclient<br/>资金门面SDK]
        ACCOUNTING[accountingconfig<br/>账务配置SDK]
    end

    SVC --> CHANNEL
    SVC --> RISK
    SVC --> PAYMENT
    SVC --> FUND
    SVC --> ACCOUNTING
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **业务模块按领域拆分**：还款校验/置灰/规则 在 repayfront-service，提前结清审核在 repayfront-audit，两者通过共享 repayfront-util 协作
- **外部调用分两层封装**：repayfront-util 中的 Delegator 直接包装 Feign SDK（薄封装��，repayfront-service 中的 Client 加入业务逻辑（如异常处理、参数转换）
- **校验逻辑通过 BizFlow Predicate 组织**：每个校验点实现为独立的 Predicate 类，通过 BizFlow 编排组合，新增校验只需新建 Predicate 并注册到流程
- **中间件统一封装**：所有中间件（BizFlow、BPM、MQ、分布式锁、序列号）在 repayfront-util/middleware/ 下提供接口 + 实现，业务层通过接口调用
- **Repository 模式隔离数据访问**：每个业务域有独立的 Repository 接口/实现/DAO/PO，Service 层不直接使用 MyBatis Mapper

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - ���名规范、代码风格