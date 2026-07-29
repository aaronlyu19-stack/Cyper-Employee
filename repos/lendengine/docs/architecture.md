# LendEngine 架构设计文档

## 1. 系统概述

LendEngine 是一个基于 Spring Boot 构建的微服务借款引擎系统,提供完整的借款业务处理能力,包括借款路由、试算、申请、审核、放款等核心功能。

### 1.1 技术栈

- **框架**: Spring Boot 2.x, Spring Cloud
- **服务注册**: Consul
- **服务调用**: Feign Client
- **消息队列**: RabbitMQ, Kafka
- **数据库**: MySQL (主从), TiDB
- **缓存**: Redis
- **配置中心**: confplus-starter
- **分布式锁**: Redis
- **对象映射**: ModelMapper
- **任务调度**: schedulerplus-starter
- **限流**: jasmine-starter
- **凭证管理**: Vault

---

## 2. 模块架构

### 2.1 模块划分

```
lendengine-parent
├── lendengine (主应用)
├── lendengine-common (公共模块)
├── lendengine-feignclient (Feign客户端)
├── lendengine-client (委托客户端)
├── lendengine-rpc (RPC服务)
└── lendengine-commonservice (公共服务)
```

### 2.2 模块说明

#### 2.2.1 lendengine (主应用模块)

**职责**:
- 系统入口,包含所有业务逻辑实现
- 提供 REST API 接口
- 实现借款核心业务流程

**关键包结构**:
```
cn.caijiajia.lendengine
├── controller          # REST控制器层
├── service            # 业务服务层
│   ├── lend           # 借款服务
│   ├── lendapply      # 借款申请服务
│   ├── trial          # 试算服务
│   ├── stage          # 分期服务
│   ├── route          # 路由服务
│   ├── coupon         # 优惠券服务
│   └── equity         # 权益服务
├── lendapply          # 借款申请流程
│   ├── bizflow        # 业务流程
│   │   ├── dto        # 流程DTO
│   │   ├── definition # 流程定义
│   │   └── process    # 流程处理器
│   └── repository     # 数据仓储
├── mapper             # MyBatis映射器
├── domain             # 领域对象
├── producer           # 消息生产者
├── consumer           # 消息消费者
└── configuration      # 配置类
```

#### 2.2.2 lendengine-common (公共模块)

**职责**:
- 定义公共DTO、BO对象
- 定义公共常量和枚举
- 提供公共工具类

**关键包结构**:
```
cn.caijiajia.lendengine.common
├── bo                 # 业务对象
├── req                # 请求对象
├── resp               # 响应对象
├── constant           # 常量和枚举
├── preloan            # 预借款相关
└── util               # 工具类
```

#### 2.2.3 lendengine-feignclient (Feign客户端模块)

**职责**:
- 暴露 lendengine 的 Feign 接口给其他服务调用

**关键接口**:
- `LendFeignClient`: 借款核心接口
- `LendApplyFeignClient`: 借款申请接口
- `LightAssetOrderFeignClient`: 轻资产订单接口

#### 2.2.4 lendengine-client (委托客户端模块)

**职责**:
- 提供对外部服务的统一调用封装
- 实现委托模式,简化服务调用

**关键委托类**:
- `LoanDelegator`: 贷款服务委托
- `CouponDelegator`: 优惠券服务委托
- `FeeCalculatorDelegator`: 费用计算服务委托
- `CardDelegator`: 银行卡服务委托
- `UserDelegator`: 用户服务委托

#### 2.2.5 lendengine-rpc (RPC服务模块，已废弃)

**职责**:
- 提供基于HTTP的RPC接口

**关键RPC类**:
- `LendRpc`: 借款RPC接口
- `LendEngineFunctionRpc`: 功能RPC接口

#### 2.2.6 lendengine-commonservice (公共服务模块)

**职责**:
- 提供跨模块共享的服务
- 提供公共业务逻辑

**关键服务**:
- `LendSourceService`: 借款来源服务
- `LoanMapService`: 贷款映射服务
- `ProductConfigService`: 产品配置服务
- `LogMonitorUtil`: 日志监控工具

---

## 3. 核心架构模式

### 3.1 BizFlow业务流程模式

**设计理念**: 将复杂的借款业务流程分解为可配置的流程节点,通过流程引擎驱动执行。

**核心组件**:

```java
// 流程上下文
lendapply/bizflow/dto/context/
├── LendApplyBo           # 借款申请业务对象

// 流程输入输出
lendapply/bizflow/dto/
├── input/                # 输入DTO
│   └── LendApplyCommitInput
└── output/               # 输出DTO

// 流程定义
lendapply/bizflow/definition/
└── [流程定义类]

// 流程处理器
lendapply/bizflow/process/commit/
├── creditaudit/          # 授信审核处理
├── ordercreate/          # 订单创建处理
└── [其他处理器]
```

**流程执行流程**:
1. 接收请求并转换为流程输入
2. 初始化流程上下文(Context)
3. 按流程定义顺序执行各个处理器(Process)
4. 每个处理器处理特定业务逻辑
5. 流程结束,返回处理结果

**优势**:
- 解耦业务逻辑,每个处理器职责单一
- 易于扩展和维护
- 支持流程配置化
- 便于追踪和审计

### 3.2 委托(Delegator)模式

**设计理念**: 对外部服务的Feign调用进行封装,提供统一的调用接口。

**实现方式**:

```java
// Feign Client定义
@FeignClient(name = "loan-service")
public interface LoanFeignClient {
    @PostMapping("/api/loan/create")
    ResponseDTO createLoan(RequestDTO request);
}

// Delegator封装
@Component
public class LoanDelegator {
    @Autowired
    private LoanFeignClient loanFeignClient;

    public LoanResult createLoan(LoanRequest request) {
        // 封装调用逻辑
        // 统一异常处理
        // 统一日志记录
        return convertResult(loanFeignClient.createLoan(convert(request)));
    }
}
```

**优势**:
- 统一异常处理
- 统一日志记录
- 便于Mock测试
- 降低外部依赖的耦合度

### 3.3 Repository模式

**设计理念**: 将数据访问逻辑封装在Repository层,业务层通过Repository访问数据。

**实现层次**:

```
Service Layer (业务层)
    ↓
Repository Layer (仓储层)
    ├── 组合多个Mapper
    ├── 处理复杂查询
    └── 事务管理
    ↓
Mapper Layer (映射层)
    └── MyBatis Mapper
    ↓
Database (数据库)
```

**关键Repository**:
- `LendApplyProxyRepository`: 借款申请代理仓储
- `LendApplyRebuildRepository`: 借款申请重建仓储

**优势**:
- 隔离数据访问细节
- 便于单元测试
- 支持复杂业务逻辑组合

### 3.4 消息驱动架构

**设计理念**: 使用消息队列实现异步处理和系统解耦。

**消息组件**:

**生产者**:
- `LendengineProducer`: 通用消息生产者
- `LendEngineTrackingProducer`: 追踪消息生产者
- `KafkaLendCostProducer`: Kafka成本消息生产者
- `LendengineEventProducer`: 事件消息生产者

**消费者**:
- `LendengineConsumer`: 通用消息消费者
- `LoanAuditMsg`: 贷款审核消息消费
- `EquityOrderCreateMsg`: 权益订单创建消息消费
- `BizFlowPullMsg`: 业务流程拉取消息消费

**消息类型**:
- **同步消息**: RabbitMQ,用于实时性要求高的场景
- **异步消息**: Kafka,用于日志、追踪、统计等场景

---

## 4. 数据架构

### 4.1 数据库配置

系统使用5个数据库实例:

| 数据库 | 类型 | 用途 | 事务支持 |
|-------|------|------|---------|
| Database 0 | lendengine (主库) | 主要业务数据读写 | ✓ |
| Database 1 | lendengine (从库) | 只读查询 | ✗ |
| Database 2 | lendfacade | 路由匹配数据 | ✗ (已下线) |
| Database 3 | hbloandeal | 历史遗留数据 | ✗ |
| Database 4 | TiDB | 分布式数据库 | ✗ |

### 4.2 关键数据表

> **详细表结构**: 请参考 [数据库表结构文档](database-schema.md)

#### 4.2.1 核心业务表

| 表名 | 说明 | 关键字段 | 备注 |
|-----|------|---------|------|
| t_lend_apply | 借款申请记录 | uid, order_no, biz_serial, apply_status, asset_bank | 主表,记录所有借款申请 |
| t_lend_record | 放款记录 | uid, order_no, biz_serial, lend_status, lend_snapshot | 实际放款记录 |
| t_lend_trans | 借款交易记录 | lend_trans_id, uid, order_no, trans_status | 交易流水 |
| t_lend_trans_extend | 交易扩展记录 | lend_trans_id, key, value | KV扩展字段 |
| t_extension | 大字段扩展表 | ext_no, content | JSON格式扩展 |

#### 4.2.2 事件和日志表

| 表名 | 说明 | 关键字段 | 备注 |
|-----|------|---------|------|
| t_event | 事件表 | event_no, event_type, next_handle_time, handled | 支持延迟和重试 |
| t_event_his | 事件历史表 | event_no, finish_time | 已完成事件归档 |
| t_lend_fail_log | 失败日志 | uid, order_no, failed_reason | 借款失败详情 |
| t_lendengine_log | 通用日志 | biz, biz_no, action | 业务操作日志 |

#### 4.2.3 管理表

| 表名 | 说明 | 关键字段 | 备注 |
|-----|------|---------|------|
| t_block_lend | 阻断借款记录 | order_no, block_status, block_handle_type | 需人工处理的订单 |

### 4.3 数据一致性保证

**主从复制**:
- Database 0 (主) → Database 1 (从)
- 写操作在主库,读操作在从库
- 事务仅在主库启用

**分布式锁**:
- 使用 Redis 实现分布式锁
- 保证关键业务操作的原子性
- 配置: `redis.distributedlock.configByRedisplus=true`

**事务管理**:
- 仅 Database 0 支持事务
- 使用 Spring `@Transactional` 注解
- 关键业务操作使用事务保护

---

## 5. 服务集成架构

### 5.1 外部服务依赖

通过 Feign Client 调用的外部服务:

| 服务 | 用途             | Feign Client |
|------|----------------|--------------|
| loan | 订单创建、试算        | LoanDelegator |
| card | 银行卡管理，已切到客户中心卡 | CardDelegator |
| paymentcore | 支付处理           | - |
| realrisk | 风险评估           | - |
| decisionflow | 决策引擎           | - |
| insure | 保险服务           | - |
| feecalculator | 费用计算           | FeeCalculatorDelegator |
| coupon | 优惠券            | CouponDelegator |
| contract | 合同管理           | - |
| esign | 电子签名           | - |
| user | 用户服务           | UserDelegator |
| fundconfig | 资金配置           | - |
| loancore | 贷款核心           | - |
| applycenter | 申请中心           | - |
| customercenter | 客户中心           | - |

### 5.2 服务调用模式

**同步调用**:
```
Controller → Service → Delegator → Feign Client → 外部服务
```

**异步调用**:
```
Service → Producer → MQ → Consumer → 处理逻辑
```

### 5.3 服务容错

**Feign配置**:
- 超时时间配置
- 重试机制
- 降级处理

**熔断机制**:
- 资方熔断配置
- 快速失败
- 错误恢复

---

## 6. 并发与性能架构

### 6.1 线程池配置

| 线程池 | 核心线程 | 最大线程 | 用途 |
|-------|---------|---------|------|
| routerExecutor | 50 | 200 | 路由操作 |
| taskExecutor | 20 | 100 | 通用任务 |
| couponExecutor | 50 | 100 | 优惠券处理 |
| schedulerExt | 50 | 500 | 定时任务 |

### 6.2 缓存策略

**Redis缓存**:
- 用户额度信息缓存
- 路由结果缓存
- 配置信息缓存

**本地缓存**:
- 产品配置缓存
- 枚举值缓存

### 6.3 分布式锁

**使用场景**:
- 订单创建
- 额度锁定
- 并发控制

**实现**:
```java
// Redis分布式锁
RedisClientWrapper.lock(key, timeout);
try {
    // 业务逻辑
} finally {
    RedisClientWrapper.unlock(key);
}
```

---

## 7. 监控与追踪架构

### 7.1 日志监控

**日志框架**: Slf4j + Logback

**日志类型**:
- 业务日志: 记录关键业务操作
- 错误日志: 记录异常和错误
- 性能日志: 记录接口耗时
- 追踪日志: 记录调用链路

**日志注解**:
```java
@LogAopSlice(logBizKey = "le_user_lend_data")
public LendGetUserLendDataResp getUserLendData(LendGetUserLendDataReq req) {
    // 业务逻辑
}
```

### 7.2 流程追踪

**FlowNode追踪**:
```java
@FlowNode(
    nodeId = "LENDENGINE_TRIAL_SCHEME",
    contextSourceType = ContextSourceType.METHOD_PARAM
)
public TrialResp trial(TrialReq req) {
    // 业务逻辑
}
```

**追踪工具**:
- `LogMonitorUtil`: 日志监控工具
- `StepBarrierTracker`: 步骤屏障追踪器

### 7.3 性能监控

**耗时监控**:
```java
@CostTimeAopSlice
@LogAopSlice(logBizKey = "le_lend_match", traceCostTime = true)
public LendMatchResp lendMatch(LendMatchReq req) {
    // 业务逻辑
}
```

**慢SQL监控**:
- 配置慢SQL阈值: 5000ms
- 自动记录慢查询日志

---

## 8. 安全架构

### 8.1 凭证管理

**Vault集成**:
- 数据库密码存储在Vault
- 配置路径前缀: `db.`
- 动态读取凭证

**配置示例**:
```properties
caijiajia.vault.pros.lendEngineOne.path=${vault.lendengine.one.path}
caijiajia.vault.pros.lendEngineOne.prefix=db.
```

### 8.2 参数校验

**校验层次**:
1. Controller层: `@Valid` 注解
2. Service层: `LendPropertyValidator`
3. BizFlow层: 自定义校验器

### 8.3 权限控制

**访问控制**:
- 基于Spring Security
- 接口级别权限控制
- 数据级别权限控制

---

## 9. 灰度发布架构

### 9.1 灰度开关

**工具类**: `LEGraySwitchUtil`

**用途**:
- 功能开关
- A/B测试
- 流量切换

**使用示例**:
```java
if (LEGraySwitchUtil.isGrayEnabled("new_feature")) {
    // 新功能逻辑
} else {
    // 旧功能逻辑
}
```

### 9.2 配置中心

**confplus-starter**:
- 动态配置管理
- 配置热更新
- 环境隔离

---

## 10. 部署架构

### 10.1 环境配置

**环境类型**:
- **local**: 本地开发环境
- **dev**: 开发环境
- **sit**: 系统集成测试环境
- **prod**: 生产环境

**配置文件**:
- `application.properties`: 基础配置
- `application-{profile}.properties`: 环境特定配置

### 10.2 Docker部署

**Dockerfile位置**:
- `dev/Dockerfile`: 开发环境镜像
- `sit/Dockerfile`: SIT环境镜像
- `prod/Dockerfile`: 生产环境镜像

**镜像构建**:
```bash
docker build -f sit/Dockerfile -t lendengine:sit .
```

### 10.3 服务注册与发现

**Eureka配置**:
```java
@EnableDiscoveryClient
@SpringBootApplication
public class Application {
    // 应用入口
}
```

---

## 11. 扩展性设计

### 11.1 业务扩展点

**产品工厂模式**:
- 支持新产品类型快速接入
- 产品配置化

**策略模式**:
- 路由策略可配置
- 风控策略可扩展
- 定价策略可调整

### 11.2 数据扩展

**扩展字段**:
- `extendField`: JSON格式扩展字段
- 支持动态扩展业务数据

**分库分表**:
- TiDB支持水平扩展
- 按用户ID分片

---

## 12. 架构演进

### 12.1 已废弃模块

- **lendfacade**: 路由匹配模块(已下线)
- **lendengine-lendfront**: 前端展示模块(即将下线)

### 12.2 未来规划

1. **服务拆分**: 将大服务拆分为更细粒度的微服务
2. **容器化**: 全面容器化部署
3. **云原生**: 迁移到云原生架构
4. **性能优化**: 缓存优化、查询优化
5. **监控升级**: 引入APM工具,提升可观测性

---

## 13. 最佳实践

### 13.1 代码规范

- 遵循阿里巴巴Java开发手册
- 统一代码风格
- 必要的注释和文档

### 13.2 测试规范

- 单元测试覆盖率 ≥ 80%
- 集成测试覆盖关键流程
- 使用Mock隔离外部依赖

### 13.3 发布规范

- 灰度发布
- 回滚预案
- 监控告警

### 13.4 运维规范

- 日志规范化
- 监控全面化
- 告警及时化

---

## 14. 参考资料

- Spring Boot官方文档
- Spring Cloud官方文档
- 阿里巴巴Java开发手册
- 微服务架构设计模式
- 领域驱动设计(DDD)
