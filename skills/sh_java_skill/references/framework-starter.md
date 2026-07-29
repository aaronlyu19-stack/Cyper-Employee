# Framework Starter 项目说明

这是一个 Spring Boot 框架启动器库（`framework-starter`），为 Java 微服务提供基础设施支持。它被设计为其他 Spring Boot 应用的依赖项，提供以下自动配置功能：

- 公共参数管理和传播
- 日志自动脱敏（手机号、身份证、银行卡）
- 分布式链路追踪（支持 Zipkin）
- 可传播的 ThreadLocal（STL）用于异步上下文传播
- 多环境支持和优雅关闭

## 高层架构

### 自动配置层

框架使用 Spring Boot 的自动配置机制（在 `META-INF/spring.factories` 中注册）：

- **`FrameworkAutoConfiguration`**：创建核心的 `AppInfo` Bean，包含部署元数据（应用名、集群、环境、可用区、服务器 IP/端口、灰度泳道配置、容器生命周期状态）
- **`ZipkinAutoConfiguration`**：配置分布式链路追踪，使用基于 Kafka 的 span 上报、自定义 HTTP 解析器用于 RESTful span 命名、自动包装线程池以传播追踪上下文
- **`StlAutoConfiguration`**：实现 `BeanPostProcessor`，自动包装所有 `ExecutorService` 和 `ThreadPoolTaskExecutor` Bean，使其具备 STL 能力
- **`SystemSpringEnvironmentPostProcessor`**：将容器环境变量桥接到 Spring 属性（如 VAULT_ADDR → caijiajia.vault.url）

### 公共参数管理系统

一个复杂的多层系统，用于管理横切关注点的请求参数：

1. **定义层**：`CommonParameterEnum` 定义 30+ 个参数（用户上下文、设备信息、追踪 ID、租户信息、灰度泳道等）
2. **存储层**：`ParameterThreadLocal` 使用 `SpreadableThreadLocal` 提供 ThreadLocal 存储，支持异步传播
3. **处理层**：`ParameterThreadLocalHelper` 集中处理参数提取（`fillParameter()`）和附加（`attachParameterToRequest()`），特殊处理包括：
    - 请求 ID 链路追踪（r_i）
    - Header 迁移（通过 `grayHeaderMap` 实现从 query 到 header 的灰度迁移）
    - 下游传播并保持上下文

**流程**：HTTP 请求 → Helper.fillParameter() → ThreadLocal → 业务逻辑 → Helper.attachParameterToRequest() → HTTP 客户端

### 日志与脱敏

多阶段数据保护架构：

1. **日志模式层**：`CaijjLogPatternLayout` 将默认的 Logback 转换器替换为支持脱敏的版本（`ShieldMessageConverter`、`ShieldThrowableProxyConverter`）
2. **字符级脱敏**：`CharShieldImpl` 使用组合模式，包含以下检测器：
    - 手机号：11 位数字，第 1 位='1'，第 2 位≥'3'
    - 身份证：15 或 18 位数字，带月份/日期校验
    - 银行卡：14-19 位数字，根据 `card.txt` 中的 3,305+ 条 BIN 规则验证
3. **字节级脱敏**：并行实现（`CharShieldOutputStream`）用于流式场景

**公共 API**：`CharShieldUtils.shield(String content)` 或使用 `Markers.SKIP_SHIELD` 跳过脱敏

### 可传播的 ThreadLocal（STL）

解决 ThreadLocal 值在线程池中丢失的问题：

- **`SpreadableThreadLocal<T>`**：增强的 ThreadLocal，具备快照/回放能力
- **`SpreadableThreadLocal.Spreader`**：`capture()` 捕获快照，`replay(snapshot)` 加载快照，`restore(backup)` 清理恢复
- **包装器**：`StlRunnable`、`StlCallable`、`ExecutorStlWrapper`、`ThreadPoolTaskExecutorStlWrapper` 自动传播 STL 上下文
- **自动包装**：当 `stl.enable=true` 时，`StlAutoConfiguration` 会包装所有 executor Bean

### 分布式链路追踪

Zipkin 集成及自定义增强：

- **上报器**：基于 Kafka（PROTO3 编码），通过 `ZipkinProperties` 配置
- **HTTP 追踪**：自定义解析器将 URL 匹配到 RESTful 模式以获得更好的 span 命名（兜底为 "HttpIn"/"HttpOut"）
- **异步支持**：`TraceRunnable`、`TraceCallable` 和 executor 包装器在跨线程时保留追踪上下文
- **MDC 集成**：`MDCScopeDecorator` 将 traceId/spanId 填充到 MDC，用于日志关联

### 环境与生命周期

- **多环境**：从 `CLUSTER_NAME` 环境变量检测：`{region}_{zone}_{env}`（local/dev/sit/pre/prod）
- **多可用区**：支持 ALI_SHUHE、ALI_ZHX、ALI_CQXD、JD_PUDAO
- **灰度发布**：基于泳道的路由，使用 `x-cjj-gray-lanes` header
- **优雅关闭**：在 Kubernetes PreStop 钩子期间发布 `ContainerPreStopEvent`，设置 `AppInfo.containerPreStop = true`

## 核心包结构

```
cn.caijiajia.framework/
├── autoconfigure/        # Spring Boot 自动配置
├── threadlocal/          # 公参 ThreadLocal 管理
├── logcontrol/
│   ├── dynamic/         # 动态日志级别管理
│   └── shield/          # 数据脱敏（字符级）
├── shield/              # 字节级脱敏实现
├── stl/                 # 可传播 ThreadLocal，用于异步上下文
├── tracing/             # Zipkin/Brave 集成
├── global/              # AppInfo、Env、Zone、常量
├── event/               # ContainerPreStopEvent 等
└── env/                 # 环境后置处理器
```

## 重要类

- **`AppInfo`**：核心元数据 Bean（应用名、集群、环境、可用区、IP、灰度配置、生命周期状态）
- **`ParameterThreadLocal`**：所有公参的 ThreadLocal 存储
- **`ParameterThreadLocalHelper`**：参数提取/附加逻辑，支持 header 迁移
- **`CharShieldUtils`**：脱敏的公共 API
- **`SpreadableThreadLocal`**：增强的 ThreadLocal，支持异步传播
- **`CaijjLogPatternLayout`**：自定义 Logback 布局，带脱敏转换器和 trace ID 注入

## 配置属性

```yaml
# 启用/禁用 STL 自动包装（默认：true）
stl.enable: true

# Zipkin 配置
zipkin:
  enable: true
  kafkaHosts: localhost:9092
  kafkaTopic: zipkin
  sampler: 1.0              # 采样率，0.0-1.0，1.0 表示全量采样
  spanFilter: ".*"          # 用于过滤 span 的正则表达式
```

## 测试说明

- 使用 JUnit 4.13.2
- Mockito 4.5.1（inline）用于 mock 静态方法和 final 类
- ByteBuddy 1.11.22 用于测试中的字节码操作
- Spring Boot Test 用于集成测试

## 关键设计模式

- **自动配置模式**：Spring Boot 的 `@EnableAutoConfiguration` 实现零配置集成
- **组合模式**：多个脱敏检测器组合在一起
- **装饰器模式**：executor 的包装器（STL、链路追踪）
- **责任链模式**：日志转换器、脱敏检测器
- **BeanPostProcessor 模式**：自动包装基础设施 Bean
- **快照/备忘录模式**：STL 上下文捕获和回放
- **注册表模式**：`ParameterThreadLocalHelper` 将参数映射到处理器

## 公共参数管理方式

1. `CommonParameterEnum` 类中定义枚举
2. `ParameterThreadLocal` 类中定义 ThreadLocal，建议放入 header 中
3. `ParameterThreadLocalHelper` 类中注册公参的 ThreadLocal 赋值和取值方式
4. 公参迁移灰度：从 query 中迁移到 header 中，注意双写双读（`ParameterThreadLocalHelper.grayHeaderMap`）

## 日志脱敏使用方法

### 脱敏规则

#### 手机号码
- 长度 11 位数字
- 第 1 位等于 1
- 第 2 位大于等于 3

#### 15 位身份证号码
- 长度 15 位数字
- 第 9、10 位小于等于 12
- 第 11、12 位小于等于 31

#### 18 位身份证号码
- 长度 18 位数字
- 第 7 位等于 1 或 2
- 第 11、12 位小于等于 12
- 第 13、14 位小于等于 31

#### 银行卡号码
- 长度 14 位到 19 位数字
- 通用过滤规则：卡长度（2 位）+ 卡宾数据（6 位），例如规则 16436738 表示：以 436738 开头的 16 位数字会被判定为银行卡
- 规则集：card.txt（共 3,305 条规则）
- 特殊过滤规则：

| 卡长度 | 卡宾长度 | 卡宾   |
|--------|----------|--------|
| 16     | 2        | 65     |
| 16     | 3        | 303    |
| 16     | 3        | 644    |
| 16     | 3        | 888    |
| 16     | 4        | 9896   |
| 19     | 3        | 103    |
| 19     | 4        | 9111   |
| 19     | 4        | 9558   |
| 14     | 6        | 360883 |
| 14     | 6        | 360884 |

### 通过日志脱敏

```java
log.info("XXXXXXX");  // 自动脱敏
```

跳过脱敏处理：
```java
log.info(Markers.SKIP_SHIELD, "XXXXXXX");
```

### 通过工具方法脱敏

```java
CharShieldUtils.shield("XXXXXXX")
```

## 日志拼接屏蔽说明

框架会自动对日志内容进行脱敏处理。为了提升性能，对于确定不包含敏感信息的大量日志内容，可以使用 `Markers.SKIP_SHIELD` 标记跳过屏蔽处理：

```java
// 需要脱敏的日志（默认）
log.info("用户手机号：13812345678");
// 输出：用户手机号：138****5678

// 跳过脱敏的日志（性能优化）
log.info(Markers.SKIP_SHIELD, "系统启动完成，耗时 1234ms");
// 输出：系统启动完成，耗时 1234ms
```

**使用建议**：
- 业务日志、请求日志、用户相关日志：使用默认方式（自动脱敏）
- 系统日志、性能日志、统计日志：使用 `SKIP_SHIELD` 跳过脱敏以提升性能

## 链路追踪采样说明

Zipkin 链路追踪支持通过 `sampler` 配置项控制采样率，以平衡系统性能和可观测性：

### 采样率配置

```yaml
zipkin:
  sampler: 1.0  # 采样率，取值范围 0.0-1.0
```

- **1.0**：全量采样（100%），所有请求都会被追踪
- **0.1**：10% 采样，每 10 个请求中约有 1 个被追踪
- **0.01**：1% 采样，每 100 个请求中约有 1 个被追踪

### 采样策略建议

| 环境       | 推荐采样率 | 说明                                   |
|------------|------------|----------------------------------------|
| 开发环境   | 1.0        | 全量采样，便于开发调试                 |
| 测试环境   | 1.0        | 全量采样，便于测试验证                 |
| 预发布环境 | 0.5        | 50% 采样，接近生产环境验证             |
| 生产环境（低流量） | 0.5-1.0 | 根据实际流量调整                      |
| 生产环境（高流量） | 0.01-0.1 | 降低采样率以减少性能开销和存储压力    |

### Span 过滤

除了采样率，还可以通过 `spanFilter` 配置正则表达式过滤不需要追踪的接口：

```yaml
zipkin:
  spanFilter: "^((?!health|actuator).)*$"  # 过滤健康检查和监控接口
```

**常用过滤规则**：
```yaml
# 排除健康检查接口
spanFilter: "^((?!health).)*$"

# 排除健康检查和监控接口
spanFilter: "^((?!health|actuator).)*$"

# 只追踪特定业务接口
spanFilter: "^/api/(user|order).*$"

# 追踪所有接口（默认）
spanFilter: ".*"
```

### 采样机制说明

- 采样决策在服务入口处做出（Head-based Sampling）
- 一旦某个请求被采样，其整个调用链都会被追踪
- 采样决策通过 TraceContext 在整个调用链中传播
- 未被采样的请求不会产生任何追踪开销

## 容器关闭事件监听

### 方式一

使用 `AppInfo.containerPreStop` 变量：
- `true` 代表容器即将关闭
- `false` 代表容器正常运行（默认）

```java
@Service
public class HealthCheckService {
    @Autowired
    private AppInfo appInfo;

    public boolean isHealthy() {
        if (appInfo.isContainerPreStop()) {
            return false;  // 容器即将关闭，标记为不健康
        }
        return true;
    }
}
```

### 方式二

监听事件 `ContainerPreStopEvent`：

```java
@Component
public class PreStopListener {
    @EventListener
    public void onPreStop(ContainerPreStopEvent event) {
        log.info("容器即将关闭，开始执行清理工作");
        // 执行优雅关闭逻辑
    }
}
```
