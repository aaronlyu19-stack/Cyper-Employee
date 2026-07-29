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
        API_OLD[REST API<br/>loancore 旧接口]
        API_NEW[REST API<br/>xdloancore 新接口]
        API_OPR[REST API<br/>loancoreopr 运营]
        JOB[Spring Batch<br/>loancorejob 批量]
    end

    subgraph 应用层
        CTRL_OLD[Controller<br/>cn.sunline.*Contoller]
        CTRL_NEW[Controller<br/>cn.caijiajia.loancore.controller]
        CTRL_OPR[Controller<br/>cn.sunline.loancoreopr.controller]
    end

    subgraph 业务逻辑层
        DDD[cls-base DDD<br/>Facility → Definition → Infrastructure]
        COMP[loancore-component<br/>Service / Processor]
        FUNC[loancore-function<br/>费用计算函数]
        CONFIG[loancore-config<br/>产品/参数配置]
    end

    subgraph 数据访问层
        JPA[JPA Repository<br/>cn.sunline.*.repos]
        MYBATIS[MyBatis Mapper<br/>cn.caijiajia.loancore.dal.zhx]
        ENTITY[JPA Entity<br/>standard.entity]
        PO[MyBatis PO<br/>zhx.po]
    end

    subgraph 基础设施
        DB[(MySQL<br/>loancore / zhxloancore_*)]
        FEIGN[Feign Client<br/>出站调用]
    end

    API_OLD --> CTRL_OLD
    API_NEW --> CTRL_NEW
    API_OPR --> CTRL_OPR
    JOB --> COMP

    CTRL_OLD --> DDD
    CTRL_NEW --> COMP
    CTRL_OPR --> COMP

    DDD --> JPA
    COMP --> JPA
    COMP --> MYBATIS
    COMP --> FUNC
    COMP --> CONFIG
    COMP --> FEIGN

    JPA --> ENTITY --> DB
    MYBATIS --> PO --> DB
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 | 说明 |
|------|------|------|------|
| **Spring Boot** | 基于 kite-parent 1.0.0.RELEASE | 应用框架 | 公司内部统一脚手架 |
| **JPA (Hibernate)** | Spring Boot 内置 | ORM - DDD 模型 | 旧架构主力 |
| **MyBatis** | Spring Boot 内置 | ORM - 复杂查询 | 新架构补充 |
| **Feign** | Spring Cloud 内置 | HTTP 客户端 | 内部服务调用 |
| **MapStruct** | 1.3.1.Final | 对象映射 | DTO/Entity 转换 |
| **Lombok** | 1.16.22 | 代码简化 | |
| **Spring Batch** | Spring Boot 内置 | 批量处理 | 日切、对账任务 |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库 | 主库 loancore，分库 zhxloancore_0~3、loancorexd0~1 |
| **Consul** | 服务注册发现 | Feign 通过 Consul 发现服务 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Manager → DAO**

- **Controller**：接口层，负责参数校验（`@Valid`）、调用 Service
- **Service**：业务编排，调用 Processor / Manager
- **Processor**：事务单元，`@Transactional` 仅在此层声明
- **Manager**：领域状态与持久化编排
- **DAO**：数据访问层，JPA + MyBatis 双模式

> 各层详细职责定义和 Do/Don't 见 [编码基线](coding-baseline.md)

### 2. DDD 分层架构（旧 loancore 服务）

旧服务采用 DDD 分层：

```
cls-base/
├── cls-base-definition/     # 领域定义（接口、值对象）
├── cls-base-facility/       # 应用服务层
├── cls-base-infrastructure/ # 基础设施层（JPA Repository 实现）
├── cls-base-infextension/   # 基础设施扩展
├── cls-base-service-api/    # 服务 API 定义
├── cls-base-service/        # 服务实现
├── cls-base-surface-api/    # 表面层 API
├── cls-base-surface/        # 表面层实现
└── cls-base-batch/          # 批量处理
```

**Controller 通过 ControllerHandler 分发** → Facility 层 → Definition 层接口 → Infrastructure 层 JPA 实现

### 3. 三层架构（新 loancoreapi 服务）

新服务采用标准三层：

**Controller → loancore-component(Service/Processor) → loancore-dal(JPA + MyBatis)**

### 4. 策略模式

`loancore-component` 中通过 `ProcessorConfiguration` 构建策略 Map：

| 策略 Map | 用途 |
|---------|------|
| `feeFunctionProcessorMap` | 费用计算处理器映射 |
| `repayCalculatorServiceMap` | 还款计算服务映射 |
| `repayIncomeServiceMap` | 还款入账服务映射 |

根据产品类型/业务场景选择不同的处理策略。

> 完整策略模式代码示例见 [参考案例](reference-cases.md)

---

## 数据访问

### JPA + MyBatis 双模式

loancore 同时使用 JPA 和 MyBatis 访问同一套数据库表：

| 模式 | 使用场景 | 位置 |
|------|---------|------|
| **JPA** | DDD 领域模型 CRUD | `loancore-dal/standard/entity` + `standard/repository` |
| **MyBatis** | 复杂查询、批量操作 | `loancore-dal/zhx/mapper` + `zhx/po` |

**JPA 配置**：
```yaml
caijiajia:
  db:
    database:
      jpa:
        daoPackage: cn.caijiajia.jpa.repository,cn.sunline.**.infrastructure.server.repos
        domainPackage: cn.caijiajia.jpa.domain,cn.sunline.**.infrastructure.shared.model
```

### 读写分离

**路由策略**：
- 写操作 → 主库
- 读操作 → 从库
- 事务内 → 主库

### 分库策略

| 数据库 | 实例 | 说明 |
|--------|------|------|
| `loancore` | dsloankernel | 主库 |
| `zhxloancore_0~3` | dsloancorezhx0~3 | 中华信（旧资方）分库 |
| `loancorexd0~1` | dsloancorecqxd0~1 | 新分库 |
| `focusloancore` | dsloankernel | 聚焦查询库 |

> 完整分库分表规则（分片键、算法）见 [约束 - 分库分表规则](constraints.md#分库分表规则)

---

## 批量处理

### Spring Batch 架构

```mermaid
graph LR
    JOB[loancorejob<br/>调度入口] --> BATCH[loancore-loancorebatch<br/>Job 定义]
    BATCH --> SB[loancore-springbatch<br/>基础设施]
    BATCH --> DAL[loancore-dal<br/>数据访问]
```

**核心批量任务**：

| Job | 类 | 说明 |
|-----|------|------|
| **日切** | `DailyCuttingJobConfig` | 每日系统日期切换，逾期计算 |
| **贷款充值** | `LoanRechargeJobConfig` | 贷款数据重新加载 |

**批量表前缀**：`kb_`（如 `kb_job_execution`、`kb_step_execution`），使用独立 `shardingDataSource1`

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式（超时配置、熔断降级、Fallback 代码）见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。以下仅列出本系统与标准的**差异配置**。

| 配置项 | 标准值 | 本系统值 | 原因 |
|--------|--------|---------|------|
| ribbon.ReadTimeout | 5000 | 10000 | 核心记账事务较长 |
| ribbon.ConnectTimeout | 3000 | 10000 | 统一配置 |
| 按服务超时覆盖 | 建议配置 | 无覆盖 | 全局共享 Ribbon 配置 |

loancore 提供 3 套 FeignClient 供外部系统调用：

| FeignClient 模块 | 目标服务 | 接口数量 |
|------------------|---------|---------|
| `loancore-feignclient` | loancore（旧） | 30+ 接口 |
| `loancoreapi-feignclient` | xdloancore（新） | 8 接口 |
| `loancoreopr-feignclient` | loancoreopr | 4 接口 |

### 出站调用

`loancore-component` 中包含 `EgressGatewayFeignClient`，通过统一出口网关调用外部系统。

### 消息队列

> 部门标准 RabbitMQ / Kafka 实现模式见 [系统集成模式](architecture/integration-patterns.md)。以下仅列出本系统的 MQ 使用概况。

| 中间件 | 用途 | 配置差异 |
|--------|------|---------|
| Kafka | 事件消费（SCRAM-SHA-256 认证） | offset=latest，新消费者组丢失历史消息 |
| RabbitMQ | 内部消息 | mqRPCTimeout 被注释，无 RPC 超时配置 |

---

## 性能优化

### 数据库优化

> 通用数据库优化规则（索引、深分页、批量操作）见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- **ShardingSphere 分库**：核心表按 uid 分 2 库 × 2 表，减少单库数据量
- **聚焦查询库**：focusloancore 独立读库，分流复杂查询压力
- **批量 chunk 调优**：台账批量 200 条/chunk（`ledgerCommitInterval`），可通过配置中心调整

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 借据并发变更 | 分布式锁 | `@DistLock(lockKeyPreFix, lockKey)` |
| 数据一致性 | 乐观锁 | JPA `@Version` (`jpaVersion` 字段) |
| 变更互斥 | 状态检查 | `LoanManager.checkJourneyLoanReg(billNo)` |

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [数据关系](data-relationships.md) - 数据库表结构
- [编码基线](coding-baseline.md) - 代码规范
