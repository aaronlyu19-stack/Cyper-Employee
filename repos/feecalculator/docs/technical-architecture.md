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
        API[REST API]
        JSONRPC[JSON-RPC<br/>Sparkling 回调]
    end

    subgraph 应用层
        Controller[Controller]
        Service[Service]
    end

    subgraph 流程编排层
        BizFlow[BizFlow 流程引擎]
        Pipeline[Pipeline 节点<br/>P10001~P20007]
        Sparkling[Sparkling 决策引擎<br/>NEWRULES 节点]
    end

    subgraph 基础设施层
        FeignClient[Feign Client]
        ConfigService[配置服务<br/>@AppConf]
    end

    subgraph 外部依赖
        Loancore[loancore<br/>订单/分期数据]
        Bankgateway[bankgateway<br/>资方试算]
        FundConfig[fundconfig<br/>资金配置]
        FundWorkshop[fundworkshop<br/>资金车间配置]
        ProductConfig[productconfig<br/>产品配置]
        Confplus[confplus<br/>动态配置]
    end

    API --> Controller
    JSONRPC --> Controller
    Controller --> Service
    Service --> BizFlow
    BizFlow --> Pipeline
    Pipeline --> Sparkling
    Pipeline --> FeignClient
    Pipeline --> ConfigService
    FeignClient --> Loancore
    FeignClient --> Bankgateway
    FeignClient --> FundConfig
    FeignClient --> FundWorkshop
    FeignClient --> ProductConfig
    ConfigService --> Confplus
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 | 选型理由 |
|------|------|------|---------|
| **Spring Boot** | 继承 springboot-parent 1.0.0.RELEASE | 应用框架 | 公司统一基座 |
| **BizFlow** | bizflow-decision（内部组件） | 流程编排引擎 | 试算流程节点化编排，支持灰度、条件分支 |
| **Sparkling** | 内部决策引擎 | 规则引擎计算 | 复杂费率计算规则外置，支持版本化规则 |
| **Feign** | feign-starter（内部封装） | HTTP 客户端 | 调用上游系统获取配置和数据 |
| **jsonrpc4j** | - | JSON-RPC 服务 | Sparkling 决策引擎回调接口 |
| **confplus** | confplus-starter（内部组件） | 动态配置 | @AppConf 注解驱动的远程配置中心 |

### 中间件

| 中间件 | 版本 | 用途 | 配置要点 |
|--------|------|------|---------|
| **MySQL** | - | 没有 | 系统排除了 DataSourceAutoConfiguration |
| **Redis** | - | 没有 | 无缓存需求 |
| **RabbitMQ** | - | 没有 | 系统排除了 RabbitAutoConfiguration |
| **Kafka** | - | 没有 | 无事件流需求 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → BizFlow Pipeline**

- **Controller**：接口层，参数校验（JSR-303）、灰度路由判断、动态视图埋点
- **Service**：业务编排层，构建 BizFlow 上下文、触发流程执行、结果校验
- **BizFlow Pipeline 节点**：各计算步骤的具体实现，每个节点是独立的 Spring Bean

### 2. 流程编排（BizFlow）

系统核心试算通过 BizFlow 流程引擎编排，使用 `PlanBizSystemTriggerService.dealSystemPlanV2` 触发。

**主要流程**：

| bizKey | 用途 |
|--------|------|
| `PF-feecalculatorfc-repayTrialV3-order_migrate` | 还款试算 V3（订单制） |
| `PF-feecalculator-order_repay_trial_v4` | 还款试算 V4（订单制） |
| `PF-feecalculatorfc-repayTrialV3-bill_migrate` | 账单还款试算 V3 |
| `PF-feecalculator-stmt_repay_trial_v4` | 账单还款试算 V4 |
| `PF-feecalculator2023-08-021690946786551` | 虚拟还款模拟 |

**BizFlow 节点类型**：
- **PROCESS**：Java 实现的业务处理节点
- **NEWRULES**：调用 Sparkling 决策引擎的规则节点
- **LOGIC_JUDGE**：条件判断节点（基于 fact 变量）

### 3. 工厂 + 策略模式（调账）

调账试算使用 `AdjustOrderV1Factory` 根据调账方向（UP/DOWN）选择不同策略实现：
- `AdjustOrderDownV1Service` - 调减策略
- `AdjustOrderUpV1Service` - 调增策略

### 4. 灰度路由

系统大量使用配置驱动的灰度路由：
- **Code/Sparkling 灰度**：借款试算支持 6 种灰度模式（SINGLE_CODE、SINGLE_SPARKLING、DOUBLE、SINGLE_GRAY、DOUBLE_GRAY、DEMOTION_CODE）
- **V3/V4 灰度**：还款试算通过 extraInfo.GRAY_FLAG 控制 V3/V4 流程切换
- **BizFlow 版本灰度**：v1.4/v1.5 引擎版本切换

---

## 数据访问

### 读写分离

没有

### 缓存策略

没有

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式（超时配置、熔断降级、Fallback 代码）见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。以下仅列出本系统与标准的**差异配置**。

| 配置项 | 标准值 | 本系统值 | 原因 |
|--------|--------|---------|------|
| 待补充 | 待补充 | 待补充 | 待补充 |

### 消息队列

没有

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 借款试算双路对比 | 异步执行 | Code 主路 + 异步 Sparkling 对比（DOUBLE 模式） |

### 数据库优化

没有

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略