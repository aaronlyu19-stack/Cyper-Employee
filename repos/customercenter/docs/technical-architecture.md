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
        API[REST API - Controller]
        MQ_IN[RabbitMQ Consumer]
        JOB[定时任务 - Job]
    end
    
    subgraph 业务层
        Service[Service]
        SnapshotSvc[CustomerSnapshotService<br/>分布式锁+变更快照]
        CloseSvc[CustomerCloseService<br/>并发校验]
    end
    
    subgraph 数据访问层
        Repo[Repository]
        Mapper[MyBatis Mapper - 主库]
        SlaveMapper[MyBatis Mapper - 从库]
        ShardMapper[ShardingSphere Mapper - 分片]
    end
    
    subgraph 外部交互层
        Feign[Feign Client]
        MQ_OUT[RabbitMQ Producer]
        Event[Spring Event Publisher]
    end
    
    subgraph 外部依赖
        MySQL[(MySQL 主库)]
        MySQLSlave[(MySQL 从库)]
        Redis[(Redis)]
        RabbitMQ[RabbitMQ]
        ExtSvc[外部微服务]
    end
    
    API --> Service
    MQ_IN --> Service
    JOB --> Service
    Service --> SnapshotSvc
    Service --> CloseSvc
    Service --> Repo
    Service --> Feign
    Service --> MQ_OUT
    Service --> Event
    Repo --> Mapper
    Repo --> SlaveMapper
    Repo --> ShardMapper
    Mapper --> MySQL
    SlaveMapper --> MySQLSlave
    ShardMapper --> MySQL
    Feign --> ExtSvc
    MQ_OUT --> RabbitMQ
    SnapshotSvc --> Redis
```

---

## 技术选型

### 核心框架

| 技术 | 用途 | 说明 |
|------|------|------|
| **Spring Boot** | 应用框架 | 基于 `springboot-parent` 1.0.0.RELEASE |
| **MyBatis** | ORM 框架 | 通过 `mybatis-starter` 集成 |
| **MapStruct** 1.5.3.Final | 对象映射 | 编译期生成转换代码，性能优于 BeanUtils |
| **ModelMapper** 1.1.0 | 通用转换 | 用于 `ResponseUtil` 统一返回值转换 |
| **Hutool** 5.8.27 | 工具库 | 加解密、字符串处理等 |
| **Guava** 32.0.1-jre | 工具库 | 本地缓存（CardBin）、集合操作 |
| **libphonenumber** 8.12.40 | 手机号处理 | 手机号解析、归属地判断 |

### 中间件

| 中间件 | 用途 | 配置要点 |
|--------|------|---------|
| **MySQL** | 主数据库 | 3 个数据源（主库、分片库、从库） |
| **Redis** | 缓存 + 分布式锁 | 客户主信息缓存、行政区划缓存、uid 粒度锁 |
| **RabbitMQ** | 消息队列 | 客户变更事件、联系人变更、卡事件通知 |
| **ShardingSphere** | 分库分表 | 号码服务 `customer_contact_collection` 按 uid 分 16 张表 |

### 服务治理

| 组件 | 用途 |
|------|------|
| **Consul** | 服务注册与发现（`registryplus-starter`） |
| **Feign** | 声明式 HTTP 客户端（`feign-starter`） |
| **Vault** | 密钥管理（数据库密码等） |
| **traceplus-starter** | 分布式链路追踪 |

---

## 架构模式

### 1. 分层架构

**Controller → Service → Repository → Mapper**

- **Controller**：接口层，参数校验、调用 Service、ResponseUtil 封装返回值
- **Service**：业务逻辑层，核心业务处理、事务控制、分布式锁、MQ 消息发送
- **Repository**：数据访问封装层，封装 MyBatis Mapper 的调用，提供语义化的数据访问方法
- **Mapper**：MyBatis Mapper 接口，直接与数据库交互

> **关键约束**：Service 层**禁止直接使用 Mapper**，必须通过 Repository 访问数据

### 2. 分布式锁 + 变更快照模式

客户信息的所有写操作统一通过 `CustomerSnapshotService.executeWithLockAndRecordLog` 执行，实现：
1. 获取 Redis 分布式锁（uid 粒度）
2. 操作前记录数据快照
3. 执行业务逻辑
4. 操作后记录变更日志
5. 释放锁

```
CustomerSnapshotService.executeWithLockAndRecordLog(uid, callback)
  → Redis Lock: CUSTOMERCENTER:CREATE:{uid}
    → 前置快照
      → callback.execute()  // 业务逻辑
        → 变更日志（customer_change_log + customer_change_detail）
          → 释放锁
```

### 3. 策略模式

多个业务场景采用策略模式实现扩展：

| 场景 | 策略接口 | 实现数量 | 路由方式 |
|------|---------|---------|---------|
| 地址解析 | `ICustomerAddressParseType` | 8 个 Parser | `AbstractCustomerAddressParser` 模板方法 |
| 客户资产信息 | `ICustomerPropertyInfoService` | 5 个 Service | `PropertyEnum` 枚举匹配 |
| 注销校验 | `CheckService` 接口 | 8 个校验器 | `CompletableFuture` 并发执行 |

### 4. 校验链模式

客户操作前通过 `CustomerVerify` 组合多个 `VerifyItem` 构成校验链，不同操作组合不同校验项。

### 5. 事件驱动

- **Spring Event**：`CustomerAddressParseEvent` 地址解析异步持久化
- **Spring Event + @Async**：客户变更事件异步通知下游

---

## 数据访问

### 多数据源配置

| 数据源 | 配置项 | 用途 | 事务管理器 |
|--------|--------|------|-----------|
| databases[0] | 主库 | 客户/银行卡/运营/基础表读写 | `transactionManager0`（primary） |
| databases[1] | 分片库 | 号码服务分片表 | `shardingTransaction-shardingDataSource1` |
| databases[2] | 从库 | 客户数据只读查询 | 无事务 |

### 读写分离

- **写操作** → 主库（databases[0]）
- **读操作** → 主库（默认）或从库（slavemapper 包下的查询）
- **从库事务** → 已禁用（`transaction.enable=false`）

### 缓存策略

| 缓存类型 | Key 模式 | 用途 | TTL |
|---------|---------|------|-----|
| Redis | `CC:MAIN:UID:{uid}` | 客户主信息 | 配置化 |
| Redis | `CC:OPERATION:INVALID_BLACK_NAME` | 姓名黑名单 | 配置化 |
| Guava Cache | 内存 | CardBin 信息 | 本地缓存 |
| 本地缓存 | `DistrictCodeCache` | 行政区划代码 | 启动时加载 |

---

## 服务调用

### Feign 调用（本系统调用外部）

| 外部系统 | FeignClient | 用途 |
|---------|-------------|------|
| divisioncode | `DivisionCodeFeignClient` | 行政区划查询 |
| lbsdata | `LbsdataFeignClient` | LBS 地址解析、境外判断 |
| hivedata | `HiveDataFeignClient` | Hive 数据查询 |
| user | `UserFeignForCustomerCenterClient` | 用户信息查询 |

> 注销流程中还通过依赖注入的方式调用多个外部系统的 FeignClient（账务、轻资产、会员、风控等）

### Feign 调用（外部调用本系统）

本系统通过 `customercenter-feignclient` 模块暴露 12 个 FeignClient 接口，供上游系统调用。详见 [系统结构 - Feign 客户端](structure.md#customercenter-feignclient（feign-客户端）)。

### 消息队列

| Exchange | 用途 | 方向 |
|----------|------|------|
| `customer.exchange.userInfoUpdate` | 客户信息变更事件 | 生产 |
| `customer.exchange.contactCollection` | 联系人变更通知 | 生产 |
| `customer.exchange.cardAddBindChannel` | 卡渠道绑定变更 | 生产 |
| `customer.exchange.bindAndPreBindCard` | 绑卡消息 | 生产 |
| `customer.exchange.cardEvent` | 卡事件（同步） | 生产 |
| `xdcustomer.exchange.closeAction` | 注销通知小贷 | 生产 |

### 流程编排

系统集成 **BizFlow 调度引擎**，用于数据一致性校验任务的流程编排：
- `CustomerDataCheckService` 提交异步数据校验
- 配置在 `application.properties` 中：`bizflow.datasource.name=transactionManager0`

---

## 性能优化

### 并发控制

| 场景 | 方案 | 实现 |
|------|------|------|
| 客户写操作并发 | Redis 分布式锁 | `LockUtil.createCustomerLock`，uid 粒度 |
| 绑卡并发 | Redis 分布式锁 | `CARD_LOCK:{uid}{cardNo}` |
| 注销多系统校验 | CompletableFuture | 8 个校验服务并行执行 |
| 地址解析持久化 | Spring Event 异步 | `@EventListener` + `@Async` |

### 线程池配置

| 线程池 | 核心线程 | 最大线程 | 队列容量 | 用途 |
|--------|---------|---------|---------|------|
| cc.common | 10 | 50 | 100 | 通用异步任务 |
| cc.main | 20 | 50 | 20 | 主业务线程池 |

### 数据库优化

> 通用数据库优化规则见 [反模式](standards/anti-patterns.md)。以下仅列出本系统特有的优化措施。

- **ShardingSphere 分表**：`customer_contact_collection` 按 uid 哈希分 16 张表，单表数据量约 4000 万
- **从库查询**：独立从库数据源，用于数据修复 Job 等批量读取场景
- **游标分页**：Redis cursor 用于数据修复 Job 批量处理，避免深分页

---

## 相关文档

- [系统概览](overview.md) - 技术栈、数据规模
- [系统结构](structure.md) - 模块划分、包结构
- [编码基线](coding-baseline.md) - 代码规范、测试策略
