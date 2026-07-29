# fundcore 编码基线

> 本文件记录 fundcore 与部门标准（`standards/coding.md`）不同的个性化约定，以及本系统特有的模式。通用规范请直接参考 `standards/coding.md`。

## 本系统特有约定

### 1. 金额存储单位：分（整数）

系统中所有金额字段（`amount`、`principal`、`interest`、`fee` 等）使用**分**作为最小单位，存储为 `int` 或 `bigint`，**禁止使用 `double`/`float` 类型存储金额**。

```java
// 正确
private Integer amount;  // 单位：分

// 错误
private Double amount;   // 浮点精度问题
private BigDecimal amount; // 本系统约定用 Integer，非 BigDecimal（接口层BO可用 BigDecimal）
```

### 2. 动态数据源路由：禁止手动设置 ThreadLocal

数据源路由由 AOP 切面（`FundCoreControllerAspect`、`JobAspect` 等）自动处理，**业务代码禁止手动调用 `DbKeyThreadlocalStore`**。

```java
// 禁止在 Service 层手动路由
DbKeyThreadlocalStore.set("YUECAI");  // 禁止

// 正确：通过 Controller 或 Job 参数传入 bank，AOP 自动路由
```

### 3. Factory 路由模式

新增资方差异化逻辑时，遵循 Factory 路由模式，**不在主流程中添加 if-else 资方判断**：

```java
// 正确：通过 Factory 路由
repayTrialServiceFactory.getService(bank).repayTrial(req);

// 禁止：在主流程中做资方 if-else 判断
if ("YUECAI".equals(bank)) {
    // ...
} else if ("CEBTRUST".equals(bank)) {
    // ...
}
```

### 4. MyBatis Generator 生成类不手动修改

`fundcore-mybatis` 模块中的 `Domain` 类和 `Mapper` 类由 MyBatis Generator 生成，**不得手动修改这些文件**。需要扩展时，在 `fundcore` 主模块中创建新的 BO 类，通过转换层处理。

### 5. Job 参数格式

所有定时任务的参数格式必须以 `bank,` 为前缀（无其他参数时省略 `,`）：

```
// 无额外参数
YUECAI

// 有额外参数
YUECAI,date=2024-01-01,type=FULL
```

### 6. 幂等控制

外部入口接口（放款、还款、入账通知）必须通过 `bizSerial` 实现幂等，在写入 `trans_log` 前检查是否已处理：

```java
// 幂等查询模式
TransLog existing = transLogMapper.selectByBizSerial(bizSerial);
if (existing != null) {
    return buildResponseFromExisting(existing);
}
// 分布式锁保护 + 双重检查
```

## 使用的公共组件

| 组件 | 用途 | 配置位置 |
|------|------|---------|
| redis-starter | Redis 连接管理 | `application.properties` redis 相关配置 |
| distributed-lock-redis-starter | Redisson 分布式锁 | 直接注入 `DistributedLock` 使用 |
| flowtrace-starter | 请求链路追踪 | 自动配置，`aspect/flowtrace/` 下有补充切面 |
| bizflow-client | 异步业务流程编排 | `BizFlowFactory.runBizFlow()` |
| hengine-sdk | 决策引擎 | 授信相关场景 |
| rabbitmq-starter | MQ 基础 | 各银行 MQ 配置 XML |

## 配置类约定

主配置类 `Configs.java`（34KB）承载了大量业务配置，新增配置时优先考虑专项配置类（`BankInfoConfigs`、`RepayConfigs` 等），避免继续往 `Configs.java` 堆加。

## 测试约定

- 测试框架：**Spock 2.3（Groovy 3.0）+ Mockito 3.12.4**，优先使用 Spock
- 测试路径：`src/test/groovy/` 下创建 Spock 测试类（`*Spec.groovy`）
- 数据库相关测试：参考部门规范 `standards/coding.md`，不 mock 数据库连接
