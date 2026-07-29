# CLAUDE.md

此文件为 Claude Code (claude.ai/code) 在此代码库中工作时提供指导，这是一个信贷借款引擎的项目，主要完成借款流程的串联任务。

## 重要说明

- **与用户交互时请使用中文**
- **当编写单元测试时不允许修改源代码**
- **代码审查前请参考 CODE_REVIEW_CHECKLIST.md**
- **测试编写和运行请参考 TEST_RUN_GUIDE.md**

## 项目概览

LendEngine 是一个基于 Spring Boot 构建的微服务贷款/借贷引擎系统，支持多种贷款产品和业务类型。采用多模块 Maven 架构，包含核心借贷逻辑、门面层、RPC 服务和 Feign 客户端等独立模块。

## 构建命令

**重要：所有 Maven 命令必须包含以下 profiles：`-P arch-v2,nexus,jdk17,sit,sit-sub`**

```bash
# 构建整个项目
mvn clean install -P arch-v2,nexus,jdk17,sit,sit-sub

# 不运行测试构建
mvn clean install -DskipTests -P arch-v2,nexus,jdk17,sit,sit-sub

# 构建特定模块
mvn clean install -pl lendengine -am -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行测试
mvn test -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行特定测试类
mvn test -Dtest=LoanCoreTrialServiceTest -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行单个测试方法
mvn test -Dtest=LoanCoreTrialServiceTest#testTrial_StandardScenario_Success -P arch-v2,nexus,jdk17,sit,sit-sub

# 打包部署
mvn clean package -P arch-v2,nexus,jdk17,sit,sit-sub

# 本地运行应用（从 lendengine 目录）
cd lendengine
mvn spring-boot:run -Dspring.profiles.active=local -P arch-v2,nexus,jdk17,sit,sit-sub
```

## 模块架构

### 核心模块

**lendengine** - 主 Spring Boot 应用
- 入口点：`cn.caijiajia.lendengine.Application`
- 包含贷款处理、申请提交、路由和试算的业务逻辑
- 管理多数据库连接（主/从、hbloandeal、TiDB）
- 集成 Eureka（服务发现）、Feign 客户端、RabbitMQ 和 Kafka

**lendengine-common** - 共享领域对象和 DTOs
- 业务对象（BOs）位于 `bo/` 包
- 请求/响应 DTOs 位于 `req/` 和 `resp/` 包
- 常量、枚举和工具类

**lendengine-feignclient** - Feign 客户端接口
- 向外部服务暴露 lendengine APIs
- 关键客户端：`LendFeignClient`、`LendApplyFeignClient`、`LightAssetOrderFeignClient`

**lendengine-client** - 外部服务调用的委托模式
- 用简化接口包装 Feign 客户端
- 示例：`LoanDelegator`、`CouponDelegator`、`FeeCalculatorDelegator`

**lendengine-rpc** - RPC 服务接口
- 基于 HTTP 的 RPC 包装器，封装 Feign 客户端
- 示例：`LendRpc`、`LendEngineFunctionRpc`

**lendengine-commonservice** - 共享服务
- 通用工具：`LendSourceService`、`LoanMapService`、`ProductConfigService`

> **注意**：lendfacade 和 lendengine-lendfront 模块已废弃,正在下线中

### 关键架构模式

**BizFlow 模式**（`lendapply/bizflow/`）
- 基于流程的贷款申请处理工作流执行
- 输入/输出 DTOs 位于 `dto/input/` 和 `dto/output/`
- Context 对象在工作流中携带状态
- 流程处理器位于 `bizflow/process/commit/`

**委托模式**（`lendengine-client/delegator/`）
- 通过 Feign 客户端提供微服务调用的抽象层
- 使外部依赖可模拟，便于测试

**消息驱动架构**
- 生产者：`LendengineProducer`、`LendEngineTrackingProducer`、`KafkaLendCostProducer`
- 消费者：`LendengineConsumer`、`LoanAuditMsg`、`EquityOrderCreateMsg`
- RabbitMQ 交换机和 Kafka 集群配置于 applicationContext.xml

**仓储模式**
- MyBatis 映射器位于 `mapper/` 包
- 领域对象位于 `domain/` 包
- 复杂数据访问位于 `lendapply/repository/`

## 数据库配置

系统使用 4 个主要数据库：

1. **Database 0** - lendengine（主库）：读写，支持事务
2. **Database 1** - lendengine（从库）：只读，不支持事务
3. **Database 3** - hbloandeal：遗留/历史数据
4. **Database 4** - TiDB：lendengine 的分布式数据库

数据库凭证存储在 Vault 中。仅 Database 0 启用事务支持。

> **注意**：Database 2 (lendfacade) 已废弃,正在下线中

## 核心业务流程

> **详细流程文档索引**: 所有核心流程的深度分析文档位于 `docs/lendengine-analysis/` 目录，包含完整的流程图、代码调用链路、BizFlow 节点说明、Mock 策略和测试用例。

### 业务流程总览

系统支持两大资产类型，每类包含 **撮合 → 路由 → 试算 → 提交** 四个核心环节：

| 环节 | 重资产 (CASH/HEAVY) | 轻资产 (API_LIGHT/TT_CASH) | 详细文档 |
|------|---------------------|---------------------------|---------|
| **撮合** | `POST /lendV3/lendMatchV2` → `LendMatchV2Service` | `POST /lendV3/lendMatchV2` → `LendMatchV2Service` (lightProcessV2) | [01-重资产撮合](docs/lendengine-analysis/01-重资产-借款撮合.md) / [05-轻资产撮合和路由](docs/lendengine-analysis/05-轻资产-借款撮合和路由.md) |
| **路由** | `GET /lendV3/lendRoute` → `LendRouteV3Service` | 撮合中同步完成 → `LightLendRouteService` | [02-重资产路由](docs/lendengine-analysis/02-重资产-借款路由.md) / [05-轻资产撮合和路由](docs/lendengine-analysis/05-轻资产-借款撮合和路由.md) |
| **试算** | `POST /lend/lend_scheme` → `HeavyTrialV2Resolver` | `POST /lend/lend_scheme` → `LightTrialV2Resolver` | [03-重资产试算](docs/lendengine-analysis/03-重资产-借款试算.md) / [06-轻资产试算](docs/lendengine-analysis/06-轻资产-借款试算.md) |
| **提交** | `POST /lend/lend_confirm` → `LendApplyCommitService` (doCommitHeavy) | `POST /lend/lend_confirm` → `LendApplyCommitService` (doCommitLight) | [04-重资产提交](docs/lendengine-analysis/04-重资产-借款提交-BizFlow完整流程.md) / [07-轻资产提交](docs/lendengine-analysis/07-轻资产-借款提交-BizFlow完整流程.md) |

**提交流程子流程文档**:
- [04-1-风控审核子流程](docs/lendengine-analysis/04-1-风控审核子流程.md) - 重资产风控审核（支持断直连和超时重试）
- [04-2-资方放款子流程](docs/lendengine-analysis/04-2-资方放款子流程.md) - 重资产资方放款（含轮询机制和二次风控）

### 需求关键词快速定位

| 需求关键词 | 涉及流程 | 核心 Service | 详细文档 |
|-----------|---------|-------------|---------|
| 额度、可用额度、可借额度 | 撮合 | `LendMatchV2Service` → `LendPlanOptimizationManage.matchLendPlanAmountLimit()` | [01-撮合](docs/lendengine-analysis/01-重资产-借款撮合.md) §5.1 |
| 资方、资金方、路由、匹配资方 | 路由 | `LendRouteV3Service` / `LightLendRouteService` | [02-路由](docs/lendengine-analysis/02-重资产-借款路由.md) |
| 费率、利息、费用、还款计划、每期应还 | 试算 | `LoanCoreTrialService` / `HeavyTrialV2Resolver` / `LightTrialV2Resolver` | [03-试算](docs/lendengine-analysis/03-重资产-借款试算.md) / [06-轻资产试算](docs/lendengine-analysis/06-轻资产-借款试算.md) |
| 提交借款、确认借款、放款、审核 | 提交 | `LendApplyCommitServiceImpl` / `LendApplyProxyCommitService` | [04-提交](docs/lendengine-analysis/04-重资产-借款提交-BizFlow完整流程.md) / [07-轻资产提交](docs/lendengine-analysis/07-轻资产-借款提交-BizFlow完整流程.md) |
| 风险阻断、风控、补件 | 撮合 + 提交 | `RiskBizBlockV4Service` (撮合) / `lendApplyLendAuditSubmit` (提交) | [01-撮合](docs/lendengine-analysis/01-重资产-借款撮合.md) §5.3 / [04-1-风控审核](docs/lendengine-analysis/04-1-风控审核子流程.md) |
| 权益、息差、优惠 | 路由 + 试算 | `EquityService` / `equityFeeDiffTrial()` | [03-试算](docs/lendengine-analysis/03-重资产-借款试算.md) §5.2 |
| 重转轻、轻资产兜底 | 路由 + 提交 | `LendRouteV3Service.getLightBottomBizflowResp()` | [02-路由](docs/lendengine-analysis/02-重资产-借款路由.md) §11.2 |
| 资方放款、轮询、重路由 | 提交 | 放款子流程 BizFlow 节点 | [04-2-放款](docs/lendengine-analysis/04-2-资方放款子流程.md) §10 |
| 分期方案、借款方案、经营计划 | 撮合 | `BizSystemTriggerService.dealSystemPlanV2()` | [01-撮合](docs/lendengine-analysis/01-重资产-借款撮合.md) §5.2 |
| 头寸、资方过滤、准入 | 路由 | `FundTcV3Service` / `PreFundAdV3Service` | [02-路由](docs/lendengine-analysis/02-重资产-借款路由.md) §7.6 |
| 预借款、授信 | 撮合 + 提交(轻) | `preLightLoan` 决策分支 | [05-轻资产撮合](docs/lendengine-analysis/05-轻资产-借款撮合和路由.md) / [07-轻资产提交](docs/lendengine-analysis/07-轻资产-借款提交-BizFlow完整流程.md) §6.1 |
| 24利率、合规 | 试算(重) | `HeavyTrialV2Resolver.twentyFourTrialHand()` | [03-试算](docs/lendengine-analysis/03-重资产-借款试算.md) §5.3 |
| 优惠券 | 试算(重) + 提交(重) | `safetyRpc.getCoupon()` | [03-试算](docs/lendengine-analysis/03-重资产-借款试算.md) §9 |
| hold帐、hold单 | 提交 | `lendApplyPushHold` / `lendApplyLendHoldDecision` | [04-2-放款](docs/lendengine-analysis/04-2-资方放款子流程.md) §7 |
| IRR、APR、利率口径 | 试算(轻) | `FunctionTools.irrToAPR()` / `fundConfig.rateCaliber` | [06-轻资产试算](docs/lendengine-analysis/06-轻资产-借款试算.md) §5.2.3 |

### 代码模块定位

| 模块包路径 | 负责流程 | 核心类 |
|-----------|---------|--------|
| `service.lend.v4.service` | 撮合 | `LendMatchV2Service`, `CustomerStrategyV4Service` |
| `service.lend.v3` | 重资产路由 | `LendRouteV3Service` |
| `service.lend.v3.bizflow` | 路由 BizFlow 节点 | `BizRouteV3Service`, `PreFundAdV3Service`, `FundStWrapperV3Service` 等 |
| `service.lend.v4.bizflow.process` | 路由缓存/前筛节点 | `LendRouteCachePreviousService`, `LendRouteBeforeAdPreviousService` |
| `service.impl.trial.resolver` | 试算解析器 | `HeavyTrialV2Resolver`, `LightTrialV2Resolver`, `TrialResolverFactory` |
| `service.loantrial` | 试算核心 | `LoanCoreTrialService` |
| `lendapply.service` | 借款提交 | `LendApplyCommitServiceImpl`, `LendApplyProxyCommitService` |
| `lendapply.bizflow.process.commit` | 提交 BizFlow 节点 | 各 `Bf*Module` 实现类 |
| `service.lend.v4.service.riskbizblock` | 风险阻断 | `RiskBizBlockV4Service` |
| `service.lendplan` | 借款方案 | `LendPlanOptimizationManage` |
| `service.lend.light` | 轻资产路由 | `LightLendRouteService` |

### BizFlow 流程 Key 速查

| 流程名称 | BizFlow Key | 版本 | 资产类型 |
|---------|-------------|------|---------|
| 重资产路由主流程 | `PF-lendbiz20201104101455_migrate` | v2 | 重资产 |
| 重资产路由全流程 | `PF-subflow20201104101906_migrate` | v9 | 重资产 |
| 重资产借款提交 | `PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate` | v14 | 重资产 |
| 重资产风控审核 | `PF-subflow-2024-01-161705371812981` | v1 | 重资产 |
| 重资产资方放款 | `PF-subflowLendEngine_LendApply_HeavyAsset_LendProcess_migrate` | v7 | 重资产 |
| 资方执行放款(共用) | `PF-subflowLendEngine_LendApply_LightAsset_dockingLendProcess_migrate` | v11 | 共用 |
| 轻资产路由主流程 | `PF-lendbiz20220927110454_migrate` | v11 | 轻资产 |
| 轻资产借款提交 | `PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate` | v7 | 轻资产 |
| 轻资产授信流程 | `PF-subflowLendEngine_LendApply_Credit_Audit_migrate` | v2 | 轻资产 |
| 轻资产轮询子流程 | `PF-subflow-2024-06-271719489078679` | v3 | 轻资产 |

### 重资产 vs 轻资产关键差异

| 维度 | 重资产 (CASH/HEAVY) | 轻资产 (API_LIGHT/TT_CASH) |
|------|---------------------|---------------------------|
| 撮合和路由 | 撮合和路由分开两个接口 | 撮合中同步完成路由 |
| 额度账户 | 重资产额度账户 | TC 额度账户 |
| 试算费率来源 | 定价系统 `safetyFetchAnnualFeeRate()` | 资方(bankgateway)直接返回 |
| 试算还款计划 | 1 套 + 异步息差试算 | 3 套: normal/amc/equity |
| 24% 利率合规 | `twentyFourTrialHand()` 处理 | 不涉及（资方自行控制） |
| 优惠券 | 支持 | 不支持 (couponId 必须 null) |
| 协议创建 | 有协议创建子流程 | 无 |
| 断直连模式 | 支持 | 不支持 |
| 预借款授信 | 无 | 有 (`preLightLoan` 决策分支) |
| 风控审核 | 独立子流程（含超时重试） | 主流程直连（无超时循环） |
| 放款轮询 | 资方重路由 + 二次风控 | 轻资产轮询子流程 |
| 重转轻 | 支持 | 不涉及 |

### 支持的业务类型

- **CASH** - 现金贷（重资产主业务）
- **API_LIGHT** - 轻资产产品（productCd: TT_CASH）
- **API_ASSET** - 基于 API 的产品
- **FLASH_PAY** - 闪付
- **BALANCE_TRANSFER** - 余额代偿（已下线）
- **LARGE_LOAN/HUGE_LOAN** - 大额贷（已下线）
- **JXD** - 急现贷（已下线）
- **BUSINESS_LOAN** - 小微业主贷（已下线）
- **HB_IMPREST** - 备用金（已下线）

### 外部服务集成（通过 Feign）

| 服务 | 功能 | 涉及流程 |
|------|------|---------|
| **loan** | 订单创建、额度查询 | 撮合、提交 |
| **feecalculator** | 费用计算、算费试算 | 试算 |
| **fundconfig** | 资金配置、资方规则、头寸 | 路由、试算 |
| **realrisk** | 风险评估、风险阻断 | 撮合、提交 |
| **decisionflow** | 决策引擎、准入策略 | 路由、提交 |
| **card** | 银行卡管理 | 提交 |
| **paymentcore** | 支付处理 | 提交(放款) |
| **coupon** | 优惠券验证/使用 | 试算(重资产) |
| **contract/esign** | 合同签署 | 提交(重资产) |
| **user** | 用户信息 | 提交 |
| **bankgateway** | 资方网关、授信 | 试算(轻资产)、提交(轻资产) |
| **modelengine** | 模型服务、资方排序 | 路由 |

## 线程和并发

线程池配置于 applicationContext.xml：
- **routerExecutor**：50-200 线程用于路由操作
- **taskExecutor**：20-100 线程用于通用任务
- **couponExecutor**：50-100 线程用于优惠券处理
- **schedulerExt**：自定义调度器，容量 50-500

通过 Redis 进行分布式锁（`redis.distributedlock.configByRedisplus=true`）

## 关键技术特性

- **灰度发布**：`LEGraySwitchUtil` 用于特性开关
- **流程追踪**：`FlowNode` 注解用于追踪
- **日志监控**：`LogMonitorUtil`、trade-logmonitor 集成
- **配置管理**：confplus-starter 用于动态配置
- **任务调度**：schedulerplus-starter 用于作业调度
- **限流**：jasmine-starter 用于流量控制
- **模型映射**：ModelMapper 用于 DTO 转换

## 测试

测试类遵循的模式：
- 使用 Builder 模式的测试数据构建器（参见测试 README 中的 `TestDataBuilder`）
- 自定义断言工具（参见 `TrialRespAssert`）
- Mockito 用于模拟依赖
- 测试命名：`test[MethodName]_[Scenario]_[ExpectedResult]`

测试示例位置：`lendengine/src/test/java/cn/caijiajia/lendengine/service/loantrial/`

## 服务层组织

服务按领域组织：
- `service.lend` - 核心借贷逻辑
- `service.lendapply` - 贷款申请处理
- `service.route` - 路由和匹配
- `service.trial` - 贷款试算
- `service.stage` - 分期/还款计划管理
- `service.coupon` - 优惠券处理
- `service.equity` - 权益/福利管理
- `service.lendrecord` - 借贷记录管理

## 重要数据表（推断）

- `t_lend_record` - 借贷记录
- `t_lend_apply` - 贷款申请
- `t_lend_equity` - 权益/福利
- `t_lend_flow_log` - 流程日志
- `t_lend_fail_log` - 失败日志
- `t_event` - 事件追踪
- `t_order_payoff` - 轻资产订单还款记录
- `t_block_lend` - 风险阻断借贷记录

## Profiles 和环境

Maven profiles：
- **arch-v2** - 架构版本 2（必需）
- **nexus** - Nexus 仓库配置（必需）
- **jdk17** - JDK 17 配置（必需）
- **sit** - 系统集成测试环境（必需）
- **sit-sub** - SIT 子配置（必需）
- **dev** - 开发环境（默认）
- **pro** - 生产环境

Spring profiles：
- **local** - 本地开发
- **dev** - 开发环境
- **sit** - SIT 环境
- **prod** - 生产环境

每个环境在 `dev/`、`sit/`、`prod/` 目录中都有自己的 Dockerfile。

## 代码质量

SonarQube 排除项配置于 lendengine/pom.xml，排除特定包（RPC、utils、生成的代码等）的分析。

## Git 分支策略

- **主分支**: master
- **功能分支**: feature/REQ-xxxxx（需求编号）
- **临时分支**: temp@xxx（临时分支，用于特定场景）
- 提交 PR 时默认合并到 master 分支

## 调试和性能分析

项目支持以下调试工具：
- **Arthas**: Java 诊断工具，输出目录为 `arthas-output/`
- **JFR (Java Flight Recorder)**: 性能分析工具，生成 .jfr 文件用于性能监控
- **日志**: 使用 LogMonitorUtil 进行日志监控和追踪

## 开关配置
- 项目有一个统一开关配置在 cn.caijiajia.lendengine.configuration.Configs.funGraySwitchNew 属性中，内容是在配置中心；
- 这个配置的结构为：
```json
{
  "switchMap": {
    "selectBankFromDataSwitch": {
      "signal": true,
       "keyStartWithsIn": "a"
    },
    "aprNewProductSwitch": {
      "signal": true,
      "keyIn": "06ea6225-decf-49ea-a19c-8909ec59fa13"
    }
  }
}
```
-  FunSwitchSmartGrayConfig.isSwitchOn() 的判断逻辑：
   1. 查找开关配置：根据 funSwitch.getFunName()（即 "selectBankFromDataSwitch"）从配置的 switchMap 中查找对应配置
   2. 检查总开关：如果 signal 为 false，直接返回 false
   3. 灰度匹配（当 signal 为 true 时）：
   - 如果配置了 keyIn，检查传入的 key是否在白名单中
   - 如果配置了 keyStartWithsIn，检查 key 是否以指定前缀开头
   - 如果两者都没配置，则全量放开（所有用户都在灰度内）
   4. 兜底策略：如果配置不存在或解析失败，使用枚举中定义的默认值（false）
- 开关funGraySwitchNew 和 cn.caijiajia.lendengine.common.util.LEGraySwitchUtil.isSwitchOn、LEFunSwitchCode一起使用，如以下代码
```java
  // 根据 cn.caijiajia.lendengine.common.constant.LEFunSwitchCode.USER_STATUS_VERIFY_GRAY.funName 和 key 判断在configs.getFunGraySwitchNew()中是否命中灰度
  LEGraySwitchUtil.isSwitchOn(
      LEFunSwitchCode.USER_STATUS_VERIFY_GRAY,  // 开关代码
      input.getCommonInput().getUid(),           // 灰度 key（用户ID）
      configs.getFunGraySwitchNew()              // 开关配置对象
  )
```

## 相关文档

项目根目录包含以下重要文档：
- **CODE_REVIEW_CHECKLIST.md** - 代码审查清单，包含重构审查标准
- **TEST_RUN_GUIDE.md** - 测试运行指南
- **TEST_COVERAGE_SUMMARY.md** - 测试覆盖率总结
- **TRIAL_RESOLVER_BASE_TEST_GUIDE.md** - Trial Resolver 基础测试指南
- **TRIAL_RESOLVER_BASE_TEST_CHECKLIST.md** - Trial Resolver 测试清单

