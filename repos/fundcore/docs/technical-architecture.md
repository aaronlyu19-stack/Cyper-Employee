# fundcore 技术架构

## 分层架构

```mermaid
graph TB
    subgraph 接入层
        C[Controller<br/>BankAppController / CertIssueController<br/>PendingOrderController / SetResultController 等]
    end
    subgraph AOP层
        A1[FundCoreControllerAspect<br/>bank 字段 → 动态数据源路由]
        A2[OperationsControllerAspect<br/>SetResultControllerAspect]
        A3[flowtrace / retry 切面]
        A4[JobAspect<br/>定时任务数据源路由]
    end
    subgraph 业务层
        S[Service<br/>standard/lend, standard/repay<br/>standard/notify, standard/credit 等]
        F[Factory 路由<br/>RepayTrialServiceFactory<br/>IncomeNotifyServiceFactory]
        BF[BizFlow 流程编排<br/>BizFlowFactory.runBizFlow]
    end
    subgraph 集成层
        FC[FeignClient<br/>payment / contract / esign<br/>loancore / fundwall / card 等]
        MQ[RabbitMQ<br/>多银行 MQ 隔离配置]
        RE[hengine-sdk<br/>规则引擎]
    end
    subgraph 数据层
        DB[(MySQL<br/>87+ 多租户 DB<br/>动态路由)]
        RD[(Redis<br/>缓存 + 分布式锁)]
    end

    C --> A1 --> S
    C --> A2
    C --> A3
    S --> F
    S --> BF
    S --> FC
    S --> MQ
    S --> RE
    S --> DB
    S --> RD
```

## 动态数据源路由

### 工作原理

所有请求通过 AOP 切面自动路由到对应资方的数据库，无需业务代码手动设置：

| AOP 切面 | 路由场景 |
|---------|---------|
| FundCoreControllerAspect | 主 Controller（BankAppController 等）按 `bank` 字段路由 |
| OperationsControllerAspect | 运营 Controller |
| SetResultControllerAspect | 结果设置 Controller |
| JobAspect | 定时任务按 `bank` 参数前缀路由 |

### 数据源分组

| 分组 | 配置属性 | 示例资方 |
|------|---------|---------|
| 主数据源 | `fundcore.data.url` | YUECAI, CEBTRUST |
| 次数据源 | `fundcore.data2.url` | ZYXJ, CITICCFC, AIBANK, ZBANK, FUMIN |
| 资金账户数据源 | `fundcore.data3.url` | ZRTRUST, SYXJ, HAIERCASH |
| LGT 平台数据源 | `fundcore.data.lgt.url` | WXQZC, DUXIAOMAN, JDGOLDBAR |
| DataHub | `mysql.address.datahubAli` | DATAHUB |

核心实现类：
- `FundcoreRoutingPolicy.java` — 路由策略（fundcore-mybatis 模块）
- `DbKeyThreadlocalStore.java` — ThreadLocal 数据源上下文（fundcore-mybatis 模块）

## 架构模式

### Factory 路由模式

系统广泛使用 Factory 模式实现资方差异化路由：

```java
// 示例：按 bank 字段路由还款试算实现
repayTrialServiceFactory.getService(bank).repayTrial(req)
// 示例：按 bank 字段路由入账通知实现
incomeNotifyServiceFactory.getService(bank).notify(req)
```

每个资方可有独立的 Service 实现，不满足条件时降级到默认实现。

### 异步处理

- 启动类 `@EnableAsync` 开启全局异步支持
- `@Async` 注解标记异步方法，使用 `ThreadPoolTaskExecutorConfig` 配置的线程池
- BizFlow 流程编排（bizflow-client）支持异步/状态化流程

### 分布式锁

使用 `distributed-lock-redis-starter`（Redisson）防止并发重复处理：

```java
DistributedLock.lock(key)  // 业务关键操作加锁
```

常见锁 key 格式：`fundcore:repay:{stageOrderNo}` 等。

### 重试机制

`aspect/retry/` 下的 AOP 切面提供请求级重试能力，避免因网络抖动导致的操作失败。

## 服务调用

### Feign 客户端

| FeignClient | 主要用途 |
|-------------|---------|
| payment-feignclient | 放款/还款支付指令下发 |
| contract-feignclient | 协议签约状态查询 |
| esign-feignclient | 电子签名验证 |
| loancore-feignclient | 贷款核心信息查询 |
| loan-feignclient | 贷款订单状态联动 |
| fundwall-feignclient | 资金交易门面 |
| fundconfig-feignclient | 资方配置中心 |
| card-feignclient | 银行卡信息 |
| filegw-feignclient | 文件网关（上传/下载） |
| fundgw-feign | 资金网关（回调处理） |
| customercenter-feignclient | 客户信息 |
| creditfront-feign | 信贷前台 |
| accountsettlement-common | 账户结算 |

### MQ 消息

RabbitMQ 手动配置（`@SpringBootApplication(exclude = {RabbitAutoConfiguration.class})`），各银行独立 MQ 配置 XML：

- `fundcore-mq-aibank.xml`
- `fundcore-mq-citiccfc.xml`
- 等（每家资方独立隔离）

## 数据访问

- **MyBatis Generator** 自动生成 Domain + Mapper + XML（fundcore-mybatis 模块）
- Mapper XML 路径：`fundcore-mybatis/src/main/resources/cn/caijiajia/fundcore/mapper/`
- 不使用 JPA/Hibernate，不引入 Spring Data
- 每个资方独立数据库 schema（87+ 数据库），schema 名 = 资方标识（如 `fundcore`、`citiccfc`、`cebtrust` 等）

## 缓存策略

- Redis 用于分布式锁（Redisson）和热数据缓存
- `redis-starter` 提供统一的 Redis 连接管理

## 规则引擎

`hengine-sdk` 集成决策引擎，用于复杂业务规则判断（如授信条件评估等）。

## 应用启动

主类：`cn.caijiajia.fundcore.Application`

```java
@SpringBootApplication(exclude = {RabbitAutoConfiguration.class})
@EnableDiscoveryClient      // 服务注册（Eureka/Consul）
@EnableAsync                // 异步处理
@ComponentScan({"cn.caijiajia", "cn.sunline"})  // 双包扫描
@ImportResource             // 导入 XML 配置（MQ 等）
```
