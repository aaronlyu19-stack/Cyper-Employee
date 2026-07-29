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
        API[REST API - 30 个 Controller]
        Runner[Runner - 启动任务]
        Job[定时任务 - 8 个 Job]
    end
    
    subgraph 应用层
        Controller[Controller - 参数校验/路由]
        Service[Service - 业务逻辑/事务]
        DoubleWrite[双写迁移组件]
    end
    
    subgraph 基础设施层
        DAO[DAO + 代理层]
        Mapper[MyBatis Mapper]
        FeignDelegate[Feign 委托]
        Producer[MQ Producer]
    end
    
    subgraph 外部依赖
        DB1[(MySQL - huanbei)]
        DB2[(MySQL - lanshan)]
        Redis[(Redis)]
        MQ[RabbitMQ]
        External[上游系统 - 12 个]
    end
    
    API --> Controller
    Job --> Service
    Runner --> Service
    Controller --> Service
    Service --> DoubleWrite
    Service --> DAO
    DoubleWrite --> FeignDelegate
    DAO --> Mapper
    Mapper --> DB1
    Mapper --> DB2
    FeignDelegate --> External
    Producer --> MQ
```

---

## 技术选型

### 核心框架

| 技术 | 版本 | 用途 | 选型理由 |
|------|------|------|---------|
| **Spring Boot** | 继承 springboot-parent | 应用框架 | 公司标准化框架 |
| **MyBatis** | mybatis-starter | ORM 框架 | 灵活 SQL 控制，动态数据源 |
| **Feign** | feign-starter | HTTP 客户端 | 服务间调用，声明式接口 |
| **Java** | 17 | 编程语言 | JDK 升级，性能提升 |

### 中间件

| 中间件 | 版本 | 用途 | 配置要点 |
|--------|------|------|---------|
| **MySQL** | 8.x | 主数据库 | 多数据源路由（huanbei/lanshan），Vault 密钥管理 |
| **Redis** | redis-starter | 缓存、分布式锁 | DistributedLock 分布式锁 |
| **RabbitMQ** | rabbitmq-starter | 消息队列 | 异步事件通知 |
| **Consul** | springboot-service-dependencies | 服务注册发现 | @EnableDiscoveryClient |

### 自研组件

| 组件 | 用途 | 说明 |
|------|------|------|
| **confplus-starter** | 业务配置管理 | @AppConf 动态配置 |
| **switch-starter** | 开关配置 | @SwitchConf 双写开关 |
| **sequence-starter** | 分布式 ID 生成 | 全局唯一 ID |
| **schedulerplus-starter** | 定时任务调度 | Job 定义 |
| **jasmine-starter** | Jasmine 框架 | 公司基础框架 |
| **distributed-lock-redis-starter** | Redis 分布式锁 | DistributedLock |
| **kms-starter** | KMS 密钥管理 | CredentialsClient/SecretKeyClient |
| **user-audit-log-starter** | 审计日志 | 操作日志自动记录 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → DAO（带代理） → Mapper**

- **Controller**：接口层，负责参数校验（@Valid）、调用 Service
- **Service**：业务层，核心业务逻辑、事务控制、调用 FeignDelegate
- **DAO**：数据访问层，带两层代理（状态转换、手机号后缀查询转换）
- **Mapper**：MyBatis Mapper，直接操作数据库

### 2. 多渠道隔离架构

**模式**：`主模块 + 渠道子包（zhx / xd / channeluser）`

**设计原因**：
- 本项目部署在三个应用中（user、zhxuser、xduser）
- 不同渠道用户数据隔离
- 通过包隔离而非模块隔离，减少代码重复

**实现**：
```
user/src/main/java/cn/caijiajia/user
├── controller/    # user 渠道
├── zhx/           # zhxuser 渠道
├── xd/            # xduser 渠道
└── channeluser/   # 渠道用户通用模块
```

### 3. 双写迁移架构

**模式**：`DoubleReaderUtils / DoubleWriterUtils + 开关控制`

**目的**：平滑迁移至 userauth 系统

**流程**：
```
查询操作 → DoubleReaderUtils.doubleReader
         → 开关值 0：走老逻辑（查本库）
         → 开关值 2：空跑对比（查本库 + 查 userauth，对比结果）
         → 开关值 1：走新逻辑（查 userauth）

写操作 → DoubleWriterUtils.doubleWriter
       → 开关值 0：只写老表
       → 开关值 2：双写（写本库 + 写 userauth）
       → 开关值 1：只写新表
```

> 完整双写实现见 [参考案例](reference-cases.md)

---

## 数据访问

### 多数据源配置

```properties
# huanbei 数据源（默认）
caijiajia.db.databases[0].dataSource.beanName=dataSourceHuanbei
caijiajia.db.databases[0].routing.key=huanbei
caijiajia.db.databases[0].routing.default=true

# lanshan 数据源
caijiajia.db.databases[1].dataSource.beanName=dataSourceLanshan
caijiajia.db.databases[1].routing.key=lanshan
caijiajia.db.databases[1].routing.default=false
```

**路由策略**：
- 通过 `DataSourceUtil.setDataSourceByUserId(uid)` 根据 uid 路由到对应数据源
- 默认数据源：huanbei

### DAO 代理层

**两层代理设计**：

| 代理类 | 功能 | 原因 |
|--------|------|------|
| `UserDaoMobileProxy` | 手机号后缀查询转换 | 历史数据手机号带 `_1`、`_2` 后缀 |
| `UserRegistryDaoWithStatusConvert` | 状态转换 | 历史数据状态空字符串为正常 |
| `UserNewLogicConvert` | 新逻辑转换 | 新老逻辑兼容 |

> user / user_registry 表不能直接读写 Mapper，必须通过代理

### 缓存策略

**没有**：本系统没有使用 Redis 缓存用户数据，直接查询数据库。

---

## 服务调用

### Feign 调用

> 部门标准 Feign 实现模式（超时配置、熔断降级、Fallback 代码）见 [系统集成模式 - 同步 RPC](../../architecture/integration-patterns.md#1-同步-rpc-模式feign)。以下仅列出本系统调用的上游系统。

| 上游系统 | FeignClient | 用途 |
|---------|------------|------|
| wxgateway | WxgatewayFeignClientV2 | 微信网关 |
| vcode | VcodeFeignClient | 验证码服务 |
| deviceinfo | DeviceInfoFeignClient | 设备信息 |
| card | CardFeignClient | 用户卡片 |
| passplus | PassplusServiceFeignClient | 密码服务 |
| personas | PersonasFeignClient | 用户画像 |
| customercenter | CustomerFeignClientProxy | 客户中心 |
| esign | EsignFeignDelegator | 电子签章 |
| flowplus | FlowplusFeignClient | 流程服务 |
| channelcoreconfig | ChannelCoreApiConfigRetriever | 渠道配置 |
| riskbizcore | RiskbizcoreFeignClient | 风控业务 |
| userauth（迁移目标） | WeixinUserLoginThirdPartyService | 用户认证（新逻辑） |

### 消息队列

> 部门标准 RabbitMQ / Kafka 实现模式见 [系统集成模式](../../architecture/integration-patterns.md)。以下仅列出本系统的 MQ 使用概况。

| 中间件 | 用途 | 配置差异 |
|--------|------|---------|
| RabbitMQ | 异步事件通知（用户注册事件、修改手机号消息） | producer 包定义消息生产者 |

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 异步处理 | 自定义线程池 | ThreadPoolTaskExecutor（核心 10，最大 50） |
| 数据迁移 | 专用线程池 | migrationThreadPoolExecutor（核心 10，最大 10） |
| 分布式锁 | Redis 分布式锁 | DistributedLock |

### 线程池配置

```java
// 主线程池
executor.setCorePoolSize(10);
executor.setMaxPoolSize(50);
executor.setQueueCapacity(1000);
executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());

// 数据迁移线程池
executor.setCorePoolSize(10);
executor.setMaxPoolSize(10);
executor.setQueueCapacity(1);
executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
```

---

## 配置开关

| 配置字段 | 默认值 | 含义 |
|---------|--------|------|
| userThirdPartyGzhCheck | 0 | 公众号查询逻辑路由：0=老逻辑，2=空跑，1=新逻辑 |
| userThirdPartyGzhDoubleWriter | 0 | 公众号写操作路由：0=只写老表，2=双写，1=只写新表 |
| userThirdUserAppBindLoginCheck | 0 | App 微信登录绑定查询路由 |
| userThirdUserAppBindLoginDoubleWriter | 0 | App 微信登录绑定写操作路由 |
| userThirdUserMiniAppBindSwitch | 0 | 小程序绑定表查询路由 |
| userThirdUserMiniAppBindDoubleWriter | 0 | 小程序绑定表写操作路由 |
| receiveChangeMobileMsg | 0 | 是否处理修改手机号消息 |
| userCompatibilityStateSwitch | 0 | 状态兼容开关 |
| userWriteNormalStateSwitch | 0 | 写入 normal 状态开关 |

> 配置类：`user/src/main/java/cn/caijiajia/user/configuration/SwitchConfig.java`

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [业务模型](business-model.md) - 领域模型、双写迁移流程
- [编码基线](coding-baseline.md) - 代码规范、测试策略