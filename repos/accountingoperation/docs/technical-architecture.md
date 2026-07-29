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
        API[REST API - 31 Controllers]
        MQ[MQ Consumer - 8 消费者]
        Job[定时任务 - 76 Jobs]
    end
    
    subgraph 应用层
        Controller[Controller]
        Service[Service - 152 个]
        BizFlow[BizFlow 流程 - 90 个]
    end
    
    subgraph 基础设施层
        Repository[Repository - 19 个]
        Mapper[MyBatis Mapper - 86 个]
        MQProducer[AccountingOperationProducer]
        FeignProxy[Feign Proxy / Delegate]
        RedisLock[DistributedLock]
    end
    
    subgraph 外部依赖
        PrimaryDB[(MySQL - accountingoperation)]
        BigprdDB[(MySQL - bigprd 只读)]
        DatahubDB[(MySQL - datahub)]
        Redis[(Redis)]
        RabbitMQ[RabbitMQ]
        External[外部系统 - 10 个]
    end
    
    API --> Controller
    MQ --> Service
    Job --> Service
    Controller --> Service
    Service --> BizFlow
    BizFlow --> Service
    Service --> Repository
    Service --> FeignProxy
    Service --> RedisLock
    Service --> MQProducer
    Repository --> Mapper
    Mapper --> PrimaryDB
    Mapper --> BigprdDB
    Mapper --> DatahubDB
    RedisLock --> Redis
    MQProducer --> RabbitMQ
    FeignProxy --> External
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 | 选型理由 |
|------|------|------|---------|
| **Java** | 8 | 运行时 | 部门统一标准 |
| **Spring Boot** | 1.x（springboot-parent） | 应用框架 | 部门统一基础框架 |
| **MyBatis** | - | ORM 框架 | 灵活 SQL 控制，适合复杂查询 |
| **Feign** | - | HTTP 客户端 | 声明式服务调用 |
| **BizFlow** | - | 流程编排 | 复杂业务流程编排（试算/提交等多步流程） |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库（3 个数据源） | primary 读写、bigprd 只读、datahub 数仓 |
| **Redis** | 分布式锁 | ElastiCache 集群，3 节点；用于工单/扣款并发控制 |
| **RabbitMQ** | 消息队列 | Fanout + Topic 交换机；cluster3 集群 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Repository → Mapper**

- **Controller**：接口层，参数校验、调用 Service，31 个 REST Controller
- **Service**：业务层，核心业务逻辑、事务控制，152 个 Service，按业务域分包（accountadjust/、chargeup/、deduction/、offline/、reconciliation/、recreateorder/、refund/、repayreversal/）
- **BizFlow**：流程编排层，90 个 BizFlow 流程类，编排多步骤复杂业务（如人工扣款试算/提交）
- **Repository**：数据访问封装层，19 个 Repository/DAO
- **Mapper**：MyBatis 数据访问层，86 个 Mapper，跨 3 个数据源

### 2. BizFlow 流程编排

BizFlow 是系统核心架构模式，用于编排多步骤的复杂业务流程。

**继承体系**：
```
BaseBizFlowProcess<T>（BizFlow 框架基类）
├── BaseMyBizFlowProcess<T>（系统通用基类，统一异常处理）
└── AbstractManualDeductBizFlowService<T>（人工扣款专用基类，增加异常状态处理）
```

**核心流程**：
- `MANUAL_DEDUCT_TRAIL_FLOW` — 人工扣款试算流程
- `MANUAL_DEDUCT_SUBMIT_FLOW` — 人工扣款提交流程
- `OFFLINE_REPAY_RESERVE_FLOW` — 线下还款预约流程

**执行机制**：
- `BizFlowExeService.runBizFlow()` — 启动新流程
- `BizFlowExeService.callBackBizFlow()` — 回调已暂停的流程（查询 bf_flow_info 表中 CALLBACK 状态的流程）
- 流程节点通过 `createSuccessProcessFlag()` 返回路由标识，决定下一步走向

**灰度路由（A/B Testing）**：

`GrayRoute` 类实现基于配置的灰度路由，决定是否使用 BizFlow 新流程：

```
灰度判断入参: (configs, uid, repayWay, repayType, orderInfos)
                    ↓
      全量走老逻辑（GRAY_ROUTE_OLD_ALL=1）→ false
                    ↓
      全量走新逻辑（GRAY_ROUTE_NEW_ALL=1）→ true
                    ↓
      按规则灰度: repayType + assetBank + uid 组合匹配
```

灰度配置通过 `@AppConf` 动态控制：
- `repayengine_gray_route_use_bizflow` — 灰度规则（按资产方/还款类型/UID）
- `repayengine_gray_route_map` — 全量开关（OLD_ALL / NEW_ALL）
- `ao_bizflow_version_up_gray_config` — BizFlow 1.5 版本升级灰度

### 3. BPM 审批集成

系统通过 Flowplus 集成 BPM 审批流程：

**调用方式**：Feign 发起审批 + MQ 接收审批结果

**涉及场景**：
- 退款审批（挂账退款、补偿退款）
- 工单调账审批
- 挂账审批（新增、信息修改）
- 销账审批
- 还款冲正审批

**回调处理**：
`AccountingoperationConsumer.receiveFlowplusMessage()` 统一接收 BPM 回调，根据 processKey 路由到不同处理逻辑：REFUND、OFFLINE_REPAY、ACCOUNT_ADJUST、REPAY_REVERSE、REMITTANCE、ORDER_TAG、RECREATE_ORDER、CHARGE_UP、POINT_ADJUST。

---

## 数据访问

### 多数据源架构

系统配置 3 个独立数据源，通过 `caijiajia.db.databases[]` 属性驱动：

| 数据源 | 数据库 | 读写模式 | MyBatis 包路径 | 事务管理器 |
|--------|--------|---------|---------------|-----------|
| databases[0] | accountingoperation | 读写 | `cn.caijiajia.accountingoperation.mapper`, `cn.caijiajia.bizflow.process.mapper` | transactionManager0 |
| databases[1] | bigprd | 只读 | `cn.caijiajia.accountingoperation.datamarket.marketmapper` | transactionManager1 |
| databases[2] | datahub | 读写 | `cn.caijiajia.accountingoperation.mapper.datahub` | transactionManager2 |

**连接池配置**：
- initialSize=3, minIdle=1, maxActive=10, maxWait=15000ms
- testOnBorrow=true, removeAbandoned=true
- 空闲检测间隔=60s, 最小空闲时间=60s

### 缓存策略

系统不使用缓存读取模式，Redis 仅用于分布式锁。

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式（超时配置、熔断降级、Fallback 代码）见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。以下仅列出本系统与标准的**差异配置**。

| 配置项 | 标准值 | 本系统值 | 原因 |
|--------|--------|---------|------|
| Retryer | 默认重试 | `Retryer.NEVER_RETRY` | 业务操作（扣款/退款）不可自动重试，防止重复执行 |

**外部调用封装**：所有 Feign 调用集中在 `accountingoperation-rpc` 模块，通过 Proxy/Delegate 模式封装：
- `LoanFeignClientProxy` — loancore 调用
- `TnqBillClientProxy` / `TnqBillClientV2` — TNQ 查询中台
- `PersonasFeignClientProxy` — 客户中心
- `PaymentFeignClient` — 支付引擎
- `FlowplusRpcService` / `FlowplusFeignDelegator` — BPM 流程
- `RepayTrialFeignClientV2` / `V3` — 还款试算

### 消息队列

> 部门标准 RabbitMQ 实现模式见 [系统集成模式](architecture/integration-patterns.md)。以下仅列出本系统的 MQ 使用概况。

| 中间件 | 用途 | 配置差异 |
|--------|------|---------|
| RabbitMQ | BPM 审批回调、扣款结果通知、对账消息 | 使用 CJJ 自定义监听框架（非标准 @RabbitListener） |

**生产者**（`AccountingOperationProducer`）：

| 方法 | Exchange | 用途 |
|------|----------|------|
| sendAdjustMsg | accountingoperation.exchange.rebuildAdjust | 调账消息 |
| sendManualDeductionResultMsg | loan.exchange.repayInfo | 人工扣款结果 |
| sendManualDeductionResultMsgNew | accountingoperation.exchange.repayMsgWithScene | 人工扣款结果（新） |
| sendRepayEmail | accountingoperation.exchange.email | 还款邮件 |
| sendOfflineRepayReserveSmsMsg | accountingoperation.exchange.repayMsgWithScene | 线下预约短信 |
| sendRemittanceMsg | accountingoperation.exchange.remittanceBack | 汇款回调 |
| sendChargeUpMsg | accountingoperation.exchange.batchChargeUp | 批量挂账 |
| sendOrderUnarchiveMessage | accountingoperation.exchange.orderUnarchive | 订单解除归档 |

**消费者**：

| 消费者类 | 监听队列/Exchange | 用途 |
|---------|------------------|------|
| AccountingoperationConsumer | flowplus.exchange.workOrder | BPM 审批回调（退款/调账/挂账/冲正等） |
| AccountingoperationConsumer | flowengine.exchange.syncEventStatus | FlowEngine 状态同步 |
| AccountingoperationConsumer | loan.exchange.accountingAdjustDone | 调账完成通知 |
| AccountingoperationConsumer | bankgateway.exchange.reexChangeSuccessInfo | 汇款处理结果 |
| ManualDeductionConsumer | tradeorder.exchange.tradeResult | 人工扣款结果（tradeorder） |
| ManualDeductionConsumer | repayengine.exchange.repayResult | 人工扣款结果（repayengine） |
| ManualDeductionConsumer | cncharge.exchange.keFuLoanFeePayResult | 客服贷后费扣款结果 |
| ReductionSignResultConsumer | aresplus.exchange.reductionSignResult | Ares 富强公证签约结果 |
| AutoRecreateOrderConsumer | reconciliation.exchange.direct.repair.step | 对账重建订单/退款 |
| BpmAddHierarchyRepaymentConsumer | - | BPM 分层还款新增 |
| BpmUpdateHierarchyRepaymentConsumer | - | BPM 分层还款更新 |
| BpmDisableOrEnableHierarchyRepaymentConsumer | - | BPM 分层还款启停 |

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 工单/扣款防重复 | 分布式锁 | Redis DistributedLock，按业务键加锁（如 `ACCOUNT_ADJUST_LOCK_PRE + workOrderNo`） |
| 异步扣款 | 消息队列 | RabbitMQ 异步接收扣款结果 |
| 批量处理 | 线程池并发 | 6 个专用线程池 |

**线程池配置**：

| 线程池 | corePoolSize | maxPoolSize | queueCapacity | 用途 |
|--------|-------------|-------------|---------------|------|
| bizflowThreadPoolExecutor | 20 | 200 | 1000 | BizFlow 流程执行 |
| taskExecutor | 15 | 100 | 20000 | 通用异步任务 |
| commonExecutor | 15 | 20 | 2000 | 通用并发查询 |
| aresDeductExecutor | 10 | 15 | 2000 | Ares 端扣款 |
| manualDeductExecutor | 10 | 15 | 2000 | 人工扣款 |
| manualDeductBatchExecutor | 10 | 15 | 2000 | 批量人工扣款 |

### 数据库优化

> 通用数据库优化规则（索引、深分页、批量操作）见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- **多数据源隔离**：大数据查询走 bigprd 只读库，避免影响主库性能
- **数据仓库分离**：datahub 数据源独立，用于数仓类查询
- **批量分区处理**：批量扣款通过 `batchPartitionSize` 配置分批提交，避免大事务

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略