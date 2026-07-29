# Distributed Lock

基于 Redis 的分布式锁实现，使用 Redisson 的 RedLock 算法，支持 Spring Boot 自动配置、集群迁移和 Prometheus 指标监控。

## 使用场景

分布式锁适用于以下场景：

- **防止重复执行**：定时任务、消息消费等场景防止并发执行
- **库存扣减**：电商秒杀、库存扣减等需要严格并发控制的场景
- **资源竞争**：多个节点竞争同一资源的访问权限
- **数据一致性**：分布式环境下保证数据操作的原子性
- **幂等性保证**：API 接口防止重复提交

## 特性

- ✅ **RedLock 算法**：基于 Redisson 实现的 RedLock 分布式锁，支持多 Redis 实例
- ✅ **零停机迁移**：支持 Redis 集群间的零停机迁移
- ✅ **Spring Boot 集成**：提供 Spring Boot Starter，开箱即用
- ✅ **Prometheus 监控**：内置 Prometheus 指标采集
- ✅ **优雅关闭**：支持应用优雅停机

## 快速开始

### 依赖引入

在项目的 `pom.xml` 中添加依赖：

```xml
<dependency>
   <groupId>cn.caijiajia</groupId>
   <artifactId>distributed-lock-redis-starter</artifactId>
   <version>${project.release.version}</version>
</dependency>
```

### 配置

在 `application.properties` 或 `application.yml` 中配置：

```properties
spring.application.name=your-application
redis.distributedlock.configByRedisplus=true
```

此方式会自动从 RedisPlus 配置中心获取 Redis 集群信息。

#### 可选配置参数

以下为默认配置，可根据需要调整：

```properties
# 最小空闲连接数（默认：5）
redis.distributedlock.connectionMinimumIdleSize=5

# 最大连接池数量（默认：64）
redis.distributedlock.connectionPoolSize=64

# 读取超时时间，单位：毫秒（默认：3000）
redis.distributedlock.readTimeout=3000

# 连接超时时间，单位：毫秒（默认：10000）
redis.distributedlock.connectTimeout=10000

# 空闲连接清除时间，单位：毫秒（默认：60000）
redis.distributedlock.idleConnectionTimeout=60000

# 发送失败重试次数（默认：3）
redis.distributedlock.retryAttempts=3

# 重试间隔，单位：毫秒（默认：500）
redis.distributedlock.retryInterval=500
```

### 基本使用

#### 注入分布式锁

```java
import cn.caijiajia.redis.client.DistributedLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class YourService {

    @Autowired
    private DistributedLock distributedLock;

    public void yourMethod() {
        String lockKey = "your-resource-key";

        distributedLock.lock(lockKey);
        try {
            // 执行需要加锁的业务逻辑
            System.out.println("执行业务逻辑");
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
}
```

#### API 说明

本库提供多个 API 以适应不同场景，主要区别在于**是否阻塞**、**时间单位**、**看门狗支持**：

| API | 是否阻塞 | 时间单位 | 看门狗支持 | 适用场景 |
|-----|---------|---------|-----------|---------|
| `tryLock(key)` | 否 | 秒 | 否 | 快速获取锁，失败立即返回 |
| `tryLock(key, wait, lease)` | 等待一段时间 | 秒 | 否 | 允许短暂等待 |
| `tryLockV1(key, wait, lease)` | 等待一段时间 | **毫秒** | **是**（-1） | 需要精确控制时间 |
| `lock(key)` | 是 | 秒 | 否 | 必须获取锁的场景 |
| `lock(key, lease)` | 是 | 秒 | 否 | 必须获取锁，自定义超时 |
| `lockInterruptibly(key, lease)` | 是 | **毫秒** | **是**（-1） | 长时间任务，需响应中断 |

---

**1. `tryLock(String key)` - 快速尝试获取锁**

```java
boolean locked = distributedLock.tryLock("resource-key");
if (locked) {
    try {
        // 业务逻辑
    } finally {
        distributedLock.unlock("resource-key");
    }
} else {
    // 获取锁失败的处理逻辑
    log.warn("无法获取锁，可能有其他节点正在处理");
}
```
- **默认等待时间**：5 秒
- **默认锁定时间**：120 秒
- **适用场景**：定时任务防重、快速失败场景

---

**2. `tryLock(String key, long waitTimeSecond, long leaseTimeSecond)` - 自定义超时的尝试获取**

```java
// 等待 5 秒，锁定 30 秒后自动释放
boolean locked = distributedLock.tryLock("resource-key", 5, 30);
if (!locked) {
    throw new BizException("系统繁忙，请稍后重试");
}
try {
    // 业务逻辑
} finally {
    distributedLock.unlock("resource-key");
}
```
- **时间单位**：秒
- **适用场景**：API 接口防重、库存扣减

---

**3. `tryLockV1(String key, long waitMillis, long leaseTimeMills)` - 毫秒级精确控制 + 看门狗**

```java
// 等待 500 毫秒，锁定 30 秒
boolean locked = distributedLock.tryLockV1("resource-key", 500, 30000);

// 开启看门狗：leaseTimeMills = -1
boolean locked = distributedLock.tryLockV1("resource-key", 500, -1);
if (locked) {
    try {
        // 长时间任务，锁会自动续期
        processLongTask();
    } finally {
        distributedLock.unlock("resource-key");
    }
}
```
- **时间单位**：毫秒
- **看门狗机制**：`leaseTimeMills = -1` 时，Redisson 会每 10 秒自动续期（默认 30 秒）
- **适用场景**：执行时间不确定的长任务

---

**4. `lock(String key)` - 阻塞等待直到获取锁**

```java
distributedLock.lock("resource-key");
try {
    // 必须执行的业务逻辑
    processOrder();
} finally {
    distributedLock.unlock("resource-key");
}
```
- **行为**：会一直阻塞直到获取锁
- **默认锁定时间**：120 秒
- **注意**：可能导致线程长时间等待，谨慎使用

---

**5. `lock(String key, Integer leaseTimeSecond)` - 自定义锁定时间的阻塞获取**

```java
// 阻塞获取锁，60 秒后自动释放
distributedLock.lock("resource-key", 60);
try {
    // 业务逻辑
} finally {
    distributedLock.unlock("resource-key");
}
```
- **时间单位**：秒

---

**6. `lockInterruptibly(String key, long leaseTimeMills)` - 可中断锁 + 看门狗**

```java
try {
    // -1 开启看门狗，自动续期
    distributedLock.lockInterruptibly("resource-key", -1);
    try {
        // 长时间任务
        processLargeDataset();
    } finally {
        distributedLock.unlock("resource-key");
    }
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    log.warn("任务被中断");
}
```
- **时间单位**：毫秒
- **看门狗机制**：`leaseTimeMills = -1`
- **适用场景**：响应线程池关闭、应用停机等中断信号

#### 使用 DistributedLockTemplate（模板模式）

```java
import cn.caijiajia.distributed.lock.core.DistributedLockTemplate;
import cn.caijiajia.distributed.lock.core.Callback;

DistributedLockTemplate template = new DistributedLockTemplate(distributedLock);

String result = template.execute("resource-key", 5, new Callback<String>() {
    @Override
    public String onAcquire() {
        // 成功获取锁后执行的逻辑
        return "success";
    }

    @Override
    public String onTimeout() {
        // 获取锁超时后执行的逻辑
        return "timeout";
    }
});
```

### 高级特性

#### 集群迁移支持

当配置中的新旧集群不一致时，系统会自动启用 `MigableDistributedLock`，在两个集群上同时加锁，确保迁移过程中的数据一致性。迁移完成后，系统会自动切换到单集群模式。

迁移过程：
1. 应用检测到新旧集群配置不同
2. 自动在两个集群同时获取锁
3. 后台监听器定期检查迁移状态
4. 迁移完成后自动切换到目标集群
5. 旧集群优雅关闭（延迟 4 分钟以确保所有锁已释放）

## 项目结构

```
distributed-lock/
├── distributed-lock-core/           # 核心接口和抽象
│   └── Lock, Callback, DistributedLockTemplate
├── distributed-lock-redis/          # Redis 实现
│   ├── impl/                        # 锁实现
│   │   ├── DistributedLockImpl      # 标准分布式锁实现
│   │   └── MigableDistributedLock   # 支持迁移的分布式锁
│   ├── metrics/                     # Prometheus 指标采集
│   └── listener/                    # 迁移状态监听器
└── distributed-lock-redis-starter/  # Spring Boot 自动配置
    ├── RedisMigableLockConfiguration
    └── RedissonClientFactory
```

## Prometheus 监控指标

系统自动采集以下指标：

| 指标名称 | 类型 | 说明 |
|---------|------|------|
| `redis_distributed_lock_requests` | Counter | 锁请求总次数 |
| `redis_distributed_lock_acquires` | Counter | 成功获取锁的次数 |
| `redis_distributed_lock_errors` | Counter | 锁操作错误次数 |
| `redis_distributed_lock_pending_millis` | Summary | 等待获取锁的耗时（毫秒）|
| `redis_distributed_lock_unlock_millis_count` | Counter | 解锁操作次数 |
| `redis_distributed_lock_unlock_millis_sum` | Counter | 解锁操作总耗时 |

所有指标带有以下标签：
- `context`: 应用名称
- `lock_cluster`: 锁集群标识

## 技术栈

- Java 8+
- Spring Boot 2.x
- Redisson 3.17.0
- Prometheus Client
- Lombok

## 注意事项

1. **锁超时设置**：合理设置 `leaseTime`，避免锁被提前释放或长时间占用
2. **异常处理**：务必在 `finally` 块中释放锁，防止死锁
3. **看门狗机制**：`leaseTime` 设为 -1 可启用 Redisson 看门狗自动续期
4. **集群迁移**：迁移期间会有性能下降（需要在两个集群加锁）
5. **优雅停机**：应用停机时会自动等待 10 秒后关闭 Redisson 客户端

