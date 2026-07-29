# Jasmine Starter

基于 Redis 的分布式限流组件，采用令牌桶（Token Bucket）算法，支持 Spring Boot 自动配置、Redis 集群和 Prometheus 指标监控。

## 使用场景

分布式限流适用于以下场景：

- **API 接口限流**：防止接口被恶意刷量或过载
- **服务降级保护**：微服务架构下保护下游服务
- **资源访问控制**：限制对稀缺资源的并发访问
- **分布式并发控制**：通过信号量控制分布式任务的并发数

## 特性

- ✅ **令牌桶算法**：基于 Redis + Lua 脚本实现的高性能限流算法
- ✅ **多使用模式**：支持限流服务配置和简易模式两种方式
- ✅ **分布式信号量**：提供并发控制能力
- ✅ **优雅降级**：Redis 故障时自动降级，不阻塞业务
- ✅ **Prometheus 监控**：内置指标采集，实时监控限流状态
- ✅ **Spring Boot 集成**：开箱即用的 Starter 组件

## 快速开始

### 依赖引入

在项目的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>jasmine-starter</artifactId>
    <version>${project.release.version}</version>
</dependency>
```

### 配置

#### 方式一：限流配置模式（推荐）

适用于微服务架构，由限流服务统一管理限流配置。

**配置文件**：

```properties
spring.application.name=your-service-name
```

系统会自动从限流服务获取 Redis 配置和限流规则。

#### 方式二：简易配置模式

适用于 TOB 产品或私有化部署场景，限流配置由应用自行管理。

**配置文件**：

```properties
# 启用简易配置模式
redis.clients.simpleRateLimiterRedisClient.hostName=127.0.0.1
```

## 基本使用

### 限流服务配置模式

```java
import cn.caijiajia.jasmine.RateLimiterClient;
import cn.caijiajia.jasmine.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    private RateLimiterClient rateLimiterClient;

    public void createOrder(String userId) {
        String rateLimiterKey = "create_order:" + userId;

        // 方式1：简单判断（Redis 故障时返回 true）
        if (!rateLimiterClient.acquire(rateLimiterKey)) {
            throw new BizException("操作太频繁，请稍后重试");
        }

        // 方式2：获取详细状态
        Token token = rateLimiterClient.acquireToken(rateLimiterKey);
        if (token == Token.FUSING) {
            throw new BizException("操作太频繁，请稍后重试");
        } else if (token == Token.ACCESS_REDIS_FAIL) {
            log.warn("限流服务异常，已降级");
        }

        // 执行业务逻辑
        doCreateOrder(userId);
    }
}
```

### 简易配置模式

```java
import cn.caijiajia.jasmine.simple.SimpleRateLimiterClient;
import cn.caijiajia.jasmine.simple.TokenBucket;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class SmsService {

    @Autowired
    private SimpleRateLimiterClient simpleRateLimiterClient;

    public void sendSms(String phone) {
        // 定义令牌桶：桶大小 10，每秒补充 1 个令牌
        TokenBucket bucket = new TokenBucket("sms:" + phone, 10, 1);

        if (!simpleRateLimiterClient.acquireToken(bucket)) {
            throw new BizException("短信发送太频繁");
        }

        // 发送短信
        doSendSms(phone);
    }
}
```

## API 说明

### RateLimiterClient（限流服务配置模式）

| API | 返回类型 | 说明 |
|-----|---------|------|
| `acquire(String key)` | `boolean` | 获取令牌，失败返回 false。Redis 故障时返回 true（fail-open） |
| `acquireToken(String key)` | `Token` | 获取令牌并返回详细状态 |
| `acquireToken(String key, Integer permits)` | `Token` | 一次性获取多个令牌 |
| `getCurrentPermits(String key)` | `CurrentTokenResp` | 查询当前令牌桶状态 |

### Token 状态枚举

| 状态 | 说明 |
|------|------|
| `PASS` | 成功获取令牌 |
| `FUSING` | 限流中（令牌不足） |
| `NO_CONFIG` | 未找到限流配置或当前应用无权限 |
| `ACCESS_REDIS_FAIL` | Redis 访问失败 |

### SimpleRateLimiterClient（简易配置模式）

| API | 返回类型 | 说明 |
|-----|---------|------|
| `acquireToken(TokenBucket tokenBucket)` | `boolean` | 根据 TokenBucket 配置获取令牌 |

### TokenBucket 配置

```java
public TokenBucket(String key, Integer bucketSize, Integer rate)
```

- `key`：限流键，建议格式：`业务场景:标识符`（如 `sms:13800138000`）
- `bucketSize`：令牌桶容量（最大令牌数）
- `rate`：令牌补充速率（每秒补充的令牌数）

## 高级特性

### 批量获取令牌

适用于需要消耗多个资源配额的场景：

```java
// 一次性获取 5 个令牌
Token token = rateLimiterClient.acquireToken("batch_task", 5);
if (token.isPass()) {
    // 执行批量任务
}
```

### 查询令牌桶状态

实时监控当前令牌数量：

```java
CurrentTokenResp resp = rateLimiterClient.getCurrentPermits("my-key");
System.out.println("当前令牌: " + resp.getCurrent() + "/" + resp.getBucketSize());
System.out.println("补充速率: " + resp.getRate() + "/秒");
```

### 分布式信号量

用于控制分布式环境下的并发数量：

```java
import cn.caijiajia.jasmine.autoconfiguration.Semaphore;
import cn.caijiajia.jasmine.autoconfiguration.Callback;

@Autowired
private Semaphore semaphore;

public void processTask(String taskId) {
    // 最多允许 3 个并发任务
    String result = semaphore.execute("data_processing", 3, new Callback<String>() {
        @Override
        public String onAcquire() {
            // 成功获取信号量，执行任务
            return processData(taskId);
        }

        @Override
        public String onFail() {
            // 信号量已满，执行降级逻辑
            return "系统繁忙，请稍后重试";
        }
    });
}
```

## 优雅降级策略

为了防止 Redis 故障导致业务中断，系统采用 **fail-open** 策略：

| API | Redis 故障行为 |
|-----|---------------|
| `acquire(String key)` | 返回 `true`（放行请求） |
| `acquireToken(String key)` | 返回 `Token.ACCESS_REDIS_FAIL` |

应用可以根据业务需求选择降级策略：

```java
Token token = rateLimiterClient.acquireToken(key);
if (token == Token.ACCESS_REDIS_FAIL) {
    // 策略1：完全放行（默认行为）
    log.warn("限流服务降级，允许请求通过");

    // 策略2：本地限流降级
    if (!localRateLimiter.tryAcquire()) {
        throw new BizException("系统繁忙");
    }
}
```

## Prometheus 监控指标

系统自动采集以下指标：

| 指标名称 | 类型 | 说明 |
|---------|------|------|
| `rate_limiter_requests_token_total` | Counter | 请求令牌总次数 |
| `rate_limiter_requests_success_total` | Counter | 成功获取令牌次数 |
| `rate_limiter_requests_failure_total` | Counter | 限流拒绝次数 |
| `rate_limiter_requests_errors_total` | Counter | Redis 错误次数 |
| `rate_limiter_millis_count` | Counter | 限流操作次数 |
| `rate_limiter_millis_sum` | Counter | 限流操作总耗时（毫秒） |

**指标标签**：

- `springapp`：应用名称
- `rateLimiterKey`：限流键

## Redis 数据结构

### 令牌桶数据结构

```
键：rate_limiter:<key>
类型：Hash

字段说明：
- last_mill_second: 上次更新时间（毫秒时间戳）
- curr_permits: 当前可用令牌数
- max_permits: 令牌桶容量
- rate: 令牌补充速率（个/秒）
- apps: 允许访问的应用列表（逗号分隔）
```

### 信号量数据结构

```
键：jasmine_semaphore:<key>
类型：Sorted Set

成员：UUID（唯一标识一次信号量获取）
分数：时间戳（用于自动清理过期条目）

特点：
- 自动过期：120 秒后自动清理
- 成员数量即为当前占用的信号量数
```

## 项目结构

```
jasmine-starter/
├── src/main/java/cn/caijiajia/jasmine/
│   ├── RateLimiterClient.java              # 中心化配置客户端
│   ├── Token.java                          # 令牌状态枚举
│   ├── CurrentTokenResp.java               # 令牌桶状态响应
│   ├── JasmineConstants.java               # 常量定义
│   ├── autoconfiguration/
│   │   ├── RateLimitedAutoConfig.java     # 中心化配置自动装配
│   │   ├── RateLimiterSimpleConfig.java   # 简易模式自动装配
│   │   ├── RedisScriptUnits.java          # Lua 脚本执行工具
│   │   ├── Semaphore.java                 # 分布式信号量
│   │   └── ...
│   └── simple/
│       ├── SimpleRateLimiterClient.java   # 简易客户端
│       └── TokenBucket.java               # 令牌桶配置模型
│
└── src/main/resources/
    ├── rate_limiter_client.lua            # 令牌桶核心算法
    ├── rate_limiter_current.lua           # 查询令牌状态
    ├── simple_rate_limiter_client.lua     # 简易限流逻辑
    ├── semaphore.lua                      # 信号量获取
    └── releaseSemaphore.lua               # 信号量释放
```

## 技术栈

- Java 8+
- Spring Boot 2.x
- Redis (redis-starter)
- Lua Script
- Prometheus Client

## 注意事项

1. **限流键设计**：建议使用 `业务场景:标识符` 格式（如 `api:userId`），避免键冲突
2. **令牌桶参数调优**：
    - `bucketSize`：应考虑突发流量的峰值
    - `rate`：设置为正常流量的 1.2-1.5 倍
