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
        API[REST API<br/>RepayApplyController等]
        MQ1[MQ Consumer<br/>QueueConsumer]
        RPC[RPC Service<br/>RepayRpc]
    end
    
    subgraph 应用层
        Service[Service 层<br/>RepayApplyBizFlowService等]
        BizFlow[BizFlow 引擎<br/>P-node 编排]
        Performer[Performer 策略<br/>扣款执行器]
    end
    
    subgraph 基础设施层
        Repo[Repository<br/>MyBatis Mapper]
        Cache[Redis<br/>分布式锁/缓存]
        MQProducer[MQ Producer<br/>RabbitTemplate]
        Client[Feign Client<br/>20+ 外部系统]
        HBaseSvc[HBase Service<br/>数据归档]
    end
    
    subgraph 外部依赖
        DBM[(MySQL Master<br/>trade + job)]
        DBS[(MySQL Slave<br/>trade + job)]
        Redis[(Redis)]
        RabbitMQ[RabbitMQ]
        HBase[(HBase)]
        External[20+ 外部系统<br/>loancore/payment/<br/>feecalculator/coupon等]
    end
    
    API --> Service
    MQ1 --> Service
    RPC --> Service
    Service --> BizFlow
    Service --> Performer
    BizFlow --> Repo
    Service --> Repo
    Service --> Cache
    Service --> Client
    Service --> MQProducer
    Service --> HBaseSvc
    Repo --> DBM
    Repo --> DBS
    Cache --> Redis
    MQProducer --> RabbitMQ
    Client --> External
    HBaseSvc --> HBase
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 | 选型理由 |
|------|------|------|---------|
| **Spring Boot** | 基于 cn.caijiajia:springboot-parent 1.0.0.RELEASE | 应用框架 | 部门统一脚手架 |
| **MyBatis** | mybatis-spring-boot-starter 2.1.0 | ORM 框架 | 部门标准 ORM |
| **Feign** | 随 Spring Cloud 版本 | HTTP 客户端 | 部门标准 RPC |
| **MapStruct** | 1.5.3.Final | Bean 映射 | 编译期生成，性能优于 BeanUtils |
| **Lombok** | 由 parent 管理 | 代码简化 | 部门标准 |
| **PageHelper** | 5.1.7 | 分页插件 | MyBatis 分页 |
| **ModelMapper** | 2.3.7 | Bean 映射（旧代码） | 运行时反射映射 |
| **Guava** | 29.0-jre | 工具库 | 集合、并发工具 |
| **Commons-Collections4** | 4.4 | 集合工具 | - |
| **Commons-Lang3** | 3.10 | 语言工具 | - |

### 中间件

| 中间件 | 版本 | 用途 | 配置要点 |
|--------|------|------|---------|
| **MySQL** | 待补充 | 主数据库（trade + job + calendar） | 读写分离，Master/Slave/Slaver 三套 Mapper |
| **Redis** | 待补充 | 分布式锁、幂等控制、缓存（Redis Plus） | 依赖 `redisplus-common` |
| **RabbitMQ** | 待补充 | 消息队列（消费：扣款结果/资方回灌；生产：还款结果/返现结果） | Fanout 交换机 |
| **HBase** | 待补充 | 历史还款数据归档（RepayArchInfo、DeductArchInfo） | 通过 HBaseService 访问 |

### 部门公共组件

| 组件 | 版本 | 用途 |
|------|------|------|
| **BizFlow** | 部门自研 | 业务流程编排引擎（`cn.caijiajia.bizflow`） |
| **Schedulerplus** | 部门自研 | 分布式定时任务框架（`cn.caijiajia.schedulerplus.client.JobExecutor`） |
| **loan-common-boot** | 项目版本 | 部门通用 Loan 工具 |
| **CjjRabbitTemplate** | 部门封装 | RabbitMQ 模板封装 |
| **cls-param-sdk** | 中原参数 SDK | 中原渠道接入 |

### 外部系统 Feign 客户端依赖

| Feign Client 依赖 | 用途 |
|-------------------|------|
| loancore-feignclient | 贷款核心 |
| feecalculator-feignclient | 算费 |
| payment-feignclient | 支付 |
| paymentcore-feignclient | 支付核心 |
| riskaccountengine-feignclient | 管制码 |
| coupon-feignclient / couponfront-feignclient | 优惠券 |
| accountbalance-feignclient | 账务余额 |
| accountingoperation-feignclient | 账务管理 |
| accountsettlement-feignclient | 结算 |
| feeclearing-feignclient | 费用清算 |
| card-feignclient | 卡管理 |
| customercenter-feignclient | 客户中心 |
| personas-feignclient | 客户画像 |
| productbase-feignclient | 产品基础 |
| standingbook-feignclient | 台账 |
| loancoreapi-feignclient | 贷款核心 API |
| assemblingengine-configclient | 装配引擎配置 |
| focusloancore-gateway | 备用贷款核心网关 |

---

## 架构模式

### 1. 分层架构

**接入层 → 应用层 → 基础设施层**

- **接入层（Controller / Consumer / RPC）**：
  - Controller：REST API 入口（RepayApplyController、RepayTrialController��
  - Consumer：MQ 消息消费（QueueConsumer.receiveDeductResult / receiveRepayApply）
  - RPC：对内 RPC 服务（RepayRpc、RepayTrialRpc）

- **应用层（Service + BizFlow + Performer）**：
  - Service：业务服务接口（IRepayApplySubmitService 等）
  - BizFlow：通过 `BizFlowClient` / `BizFlowStatelessClient` 执行流程节点编排
  - Performer：策略模式的扣款执行器，按支付工具分发

- **基础设施层（Repository + Client + Cache + MQ + HBase）**：
  - Repository：MyBatis Mapper + Repository 封装
  - Client：Feign 客户端封装
  - Cache：RedisService 封装
  - MQ：CjjRabbitTemplate 封装
  - HBase：HBaseService 数据归档

### 2. BizFlow 流程编排（核心模式）

**模式**：将复杂业务流程拆解为独立的流程节点（Process Node），由 BizFlow 引擎根据配置编排执行

**核心组件**：
- `BizFlowClient` - 有状态流程客户端
- `BizFlowStatelessClient` - 无状态流程客户端
- `BizSystemTriggerService` - 流程触发服务
- `RepayBizFlowProcessNodeBeanFactory` - 流程节点 Bean 工厂（注册 100+ P-node Bean）

**节点命名规范**：
```
P + 6位编码 + [版本后缀]
示例：
  P000000             - 根节点
  P010002S3           - 版本 S3
  P020001S3           - 版本 S3
  PH040001            - 重资产专用
  PR030817S3          - 特殊路由
  PS110001            - 售后还款节点
  PL070001            - 轻资产同步
```

**流程版本路由**（灰度方式）：
- HEAVYASSET_V4_0_0 → heavyAssetV4RepayApplyBizFlow
- HEAVYASSET_V3_1_0 → heavyAssetRepayApplyBizFlow310
- LIGHTASSET_V3_1_0 → lightAssetRepayApplyBizFlow
- LIGHTASSET_V3_2_0 → lightAssetSyncRepayBizFlow
- ENJOYPAY_V3_3_0 → repayApplyByBizFlow

> 详细的流程编排与具体节点职责参见功能文档 [current/还款申请.md](current/还款申请.md)

### 3. 策略模式（支付工具与执行器）

**模式**：按支付工具类型分派 Performer 执行扣款

**支付工具类型**（PayType 枚举）：TOUTIAO_PAY / SYSTEM_PAY / WECHAT_PAY / DEBIT_CARD / OVER_PAY / AO_OFFLINE_PAY / BGW_OFFLINE_PAY / COUPON_PAY / DEDUCT_PAY / ZHONGYUAN_PAY / FUND_OFFLINE_PAY / ALIPAY_SDK / ALIPAY_API / XYXJ_PAY / XWBANK_PAY / FMFR_PAY

**执行器实现**（Performer）：
- `PaymentRepayPerformerImpl` - 银行卡代扣（数禾支付通道）
- `WeChatRepayPerformerImpl` - 微信支付
- `ThirdPayRepayPerformerImpl` - 第三方支付
- `OverPayRepayPerformerImpl` - 溢缴款
- `AoOfflinePayRepayPerformerImpl` - 数禾线下支付
- `FundOfflinePayRepayPerformer` - 资方线下支付
- `BankGateWayRepayPerformerImpl` - 银行网关
- `CouponRepayPerformerImpl` - 优惠券抵扣
- `ZhongYuanRepayPerformer` - 中原支付
- `FocusLoanCoreRepayPerformerImpl` - 备用贷款核心支付

**IPayTool 工具接口**（repayengine-domain/bo/paytool）：13 种实现，封装每种支付工具的特性和行为

### 4. 事件驱动（异步事件处理）

**模式**：将耗时或需要异步补偿的操作通过事件表 + 定时 Job 异步处理

**事件类型**（EventType）：
- `repayengine.repayRebate` - 优惠返现事件
- `repayengine.repayRefund` - IRR36 返现/提前结清退款事件
- `repayengine.notice.deductResult` - 扣款结果通知
- `repayengine.notice.incomeNotify` - 入账结果通知
- `repayengine.notice.incomeResultToAs` - 入账结果推送结算
- `repayengine.common.compensate` - 公共异步补偿
- `repayengine.msg.repayResult` - 还款结果消息发送

**执行方式**：事件写入 `repay_event` 表 → 定时 Job（RebateHandleJob / RefundHandleJob 等）扫描处理 → 事件处理完成后更新状态

> 详细事件处理参见功能文档 [current/事件处理.md](current/事件处理.md)

---

## 数据访问

### 多数据源与读写分离

**数据源配置**（application.properties）：

```properties
# databases[0] - Trade Master（主库读写）
caijiajia.db.databases[0].dataSource.url=jdbc:mysql://${mysql.address.tradeMaster}/${mysql.database.repayengine}
caijiajia.db.databases[0].mybatis.basePackage=cn.caijiajia.repayengine.repository.mapper,...

# databases[1] - Job Slave（Job 从库)
caijiajia.db.databases[1].mybatis.basePackage=cn.caijiajia.repayengine.repository.slaver.mapper

# databases[2] - Job Master（Job 主库）
caijiajia.db.databases[2].mybatis.basePackage=cn.caijiajia.repayengine.repository.master.mapper

# databases[3] - Trade Slave（主业务从库，只读）
caijiajia.db.databases[3].mybatis.basePackage=cn.caijiajia.repayengine.repository.slaveMapper
caijiajia.db.databases[3].transaction.enable=false

# databases[4] - Calendar（日历库，独立库）
caijiajia.db.databases[4].mybatis.basePackage=cn.caijiajia.repayengine.repository.calendar.mapper
```

**路由策略**：
- 主业务读写 → `repository.mapper`（trade master）
- 主业务只读 → `repository.slaveMapper`（trade slave）
- Job 写操作 → `repository.master.mapper`（job master）
- Job 读操作 → `repository.slaver.mapper`（job slave）
- 日历查询 → `repository.calendar.mapper`（calendar db）

**查询路由开关**：通过 `repayengine_query_from_slave_switch`（BOOLEAN 类型 AppConf）动态控制是否走从库查询

### 缓存策略

**Redis 使用场景**：
- **分布式锁**：还款申请幂等性控制（防重复提交）
- **幂等缓存**：扣款结果幂等处理
- **计数器**：每小时退款金额限额累加（`repayengine:refund:{hour}`）
- **Job 进度**：数据归档/清理 Job 的断点续传进度追踪

**封装**：通过 `RedisService` + `RedisClientWrapperBeanFactory` 统一访问

### HBase 归档

**归档对象**：RepayApply、DeductBill、RepaymentBill、PayItems、StagePlanItems
**归档表**：`RepayArchInfo`、`DeductArchInfo`
**归档 Job**：`RepayDataArchJob`
**查询回溯**：`queryRepayApply` / `queryDeductBill` 接口在 MySQL 查不到时 fallback 到 HBase
**开关**：通过 `repayengine_hbase_query_config`（MAP 类型 AppConf）控制 HBase 查询开关和灰度用户

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式（超时配置、熔断降级、Fallback 代码）见 [系统集成模式 - 同步 RPC](architecture/integration-patterns.md#1-同步-rpc-模式feign)。以下仅列出本系统与标准的**差异配置**。

| 配置项 | 标准值 | 本系统值 | 原因 |
|--------|--------|---------|------|
| 灰度路由 | 无 | 通过 `GrayRouteServiceImpl` 和 `repayengine_gray_api_conf` 动态切换不同版本的 Feign 客户端 | BizFlow 版本灰度发布 |
| 多版本 Client | 单一版本 | FeecalculatorClient 并存 V1/V2/V3 三个版本 | 算费服务能力渐进迁移 |

**Feign 客户端封装**：所有外部系统 Feign 调用统一封装在 `repayengine-client/feign/` 下，对 Service 层屏蔽直接依赖 feign 接口

### 消息队列

> 部门标准 RabbitMQ 实现模式见 [系统集成模式](architecture/integration-patterns.md)。以下仅列出本系统的 MQ 使用概况。

| 方向 | 交换机/队列 | 用途 |
|------|------------|------|
| **消费** | `repayengine.queue.repayApply`（from `fundcore.exchange.batchDeduct.success.notify`） | 消费资方还款回灌消息 |
| **消费** | `${spring.application.name}.queue.deductResult`（from `payment.exchange.userPayResult`） | 消费支付系统扣款结果 |
| **生产** | `repayengine.exchange.repayResult` | 发送还款结果消息（下游：loanproduct / cnloan / autodeduct） |
| **生产** | `repayengine.exchange.refundResult` | 发送结清返现结果消息 |

**消费者条件装配**：
- `ConsumerRechargeMqConfig` — `consumer.mq.recharge=true` 时导入 `application-recharge-mq.xml`
- `ConsumerDeductResultMqConfig` — `consumer.mq.deduct.result=true` 时导入 `application-deduct-result-mq.xml`
- 并发数：3，预取：5

**生产者**：`repayengineapi-service` 中的 `RabbitTemplate`（@Component("repayengineapiRabbitTemplate")），封装 `CjjRabbitTemplate.convertAndSend()`

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 还款申请幂等 | Redis 分布式锁 | RedisService |
| 扣款单批量并发查询 | CompletableFuture + 线程池 | ThreadPoolTaskExecutorBeanFactory（repayengine-service） / ThreadPoolTaskExecutorBeanConfig（repayengineapi-service） |
| 扣款结果并发消费 | MQ 并发消费 | concurrency=3, prefetch=5 |
| 退款金额限流 | Redis 小时级计数器 | `repayengine:refund:{hour}` + `estimated_total_refund_amt_cent_pper_hour` 限额 |

### 数据库优化

> 通用数据库优化规则（索引、深分页、批量操作）见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- **读写分离**：非事务读走从库，减轻主库压力
- **Job 独立从库**：Job（归档/清理）使用独立的 Job 从库，避免影响主业务
- **HBase 冷热分离**：历史数据归档到 HBase，MySQL 只保留热数据（通过 RepayDataArchJob + RepaySelectForDeleteJob 组合实现）
- **批量查询限制**：`query_deduct_bill_by_repay_apply_no_limit_size`（AppConf，prod=200）限制批量查询扣款单数量
- **并发查询超时**：`query_deduct_bill_wait_milliseconds`（AppConf，prod=8000ms）控制并发查询等待时间

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略