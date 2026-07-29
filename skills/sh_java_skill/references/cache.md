# Cache-Starter

企业级多级缓存框架，支持本地缓存（Caffeine）、分布式缓存（Redis）及组合缓存，提供完整的缓存同步、穿透防护、雪崩防护等解决方案。

## 目录

- [特性](#特性)
- [快速开始](#快速开始)
- [架构设计](#架构设计)
- [配置说明](#配置说明)
- [使用方式](#使用方式)
    - [编程式调用](#编程式调用)
    - [Spring Cache注解](#spring-cache注解)
- [多级缓存策略](#多级缓存策略)
- [缓存同步机制](#缓存同步机制)
- [高级特性](#高级特性)
- [性能监控](#性能监控)
- [最佳实践](#最佳实践)
- [常见问题](#常见问题)

---

## 特性

### 核心功能
- **多级缓存架构**：支持本地（Caffeine）、远程（Redis）、组合（Local+Remote）三种缓存模式
- **缓存同步**：支持Redis Pub/Sub和RocketMQ两种分布式缓存同步机制
- **缓存穿透防护**：自动缓存空对象，防止缓存穿透攻击
- **缓存雪崩防护**：TTL随机化（±5秒），防止缓存雪崩
- **缓存击穿防护**：基于Key的分布式锁，防止热点数据击穿
- **Spring Cache集成**：完整支持`@Cacheable`、`@CachePut`、`@CacheEvict`注解
- **多Redis支持**：不同cacheName可映射到不同Redis集群
- **性能监控**：集成Prometheus指标，实时监控缓存命中率、延迟等

### 技术亮点
- **双检锁模式**：保证并发场景下的性能和一致性
- **灵活序列化**：支持Jackson、FastJSON等多种序列化方式
- **优雅降级**：缓存异常不影响业务逻辑
- **自动化配置**：Spring Boot Auto-Configuration，开箱即用

---

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>cache-starter</artifactId>
    <version>${project.release.version}</version>
</dependency>
```

### 2. 基础配置

#### 单级缓存 - 仅使用Redis

```properties
spring.application.name=your-application

# 缓存模式：remote（仅分布式缓存）
caijiajia.cache.model=remote
caijiajia.cache.remote=true

# Redis配置
caijiajia.cache.remoteCache.userCache=userRedis
redis.clients.userRedis.hostName=localhost
redis.clients.userRedis.port=6379
redis.clients.userRedis.database=0
redis.clients.userRedis.model=COMPLEX
redis.clients.userRedis.redisSerializerBeanName=jacksonRedisSerializers
```

#### 单级缓存 - 仅使用本地缓存

```properties
# 缓存模式：local（仅本地缓存）
caijiajia.cache.model=local
caijiajia.cache.local=true
caijiajia.cache.localSize=1000
caijiajia.cache.localTtl=300
```

#### 多级缓存 - 本地 + Redis

```properties
# 缓存模式：combo（二级缓存）
caijiajia.cache.model=combo
caijiajia.cache.local=true
caijiajia.cache.remote=true

# 本地缓存配置
caijiajia.cache.localSize=1000
caijiajia.cache.localTtl=300

# 分布式缓存配置
caijiajia.cache.remoteCache.userCache=userRedis
caijiajia.cache.remoteTtl=3600

# 缓存同步配置（使用RocketMQ）
caijiajia.cache.evictionType=rocket
caijiajia.cache.evictionTopic=cache-eviction-topic

# Redis配置
redis.clients.userRedis.hostName=localhost
redis.clients.userRedis.port=6379
redis.clients.userRedis.database=0
redis.clients.userRedis.model=COMPLEX
redis.clients.userRedis.redisSerializerBeanName=jacksonRedisSerializers
```

### 3. Redis序列化配置

```java
@Configuration
public class RedisSerializerConfig {

    @Bean
    public RedisSerializers jacksonRedisSerializers() {
        // 使用FastJSON序列化
        return RedisSerializersFactory.getSerializers(SerializerType.FAST_JSON);

        // 或者使用Jackson序列化
        // return RedisSerializersFactory.getSerializers(SerializerType.JACKSON);
    }
}
```

### 4. 简单使用示例

```java
@Service
public class UserService {

    @Autowired
    private CacheManager cacheManager;

    public User getUser(String userId) {
        // 方式1：手动获取和设置缓存
        User user = (User) cacheManager.get("userCache", userId);
        if (user == null) {
            user = loadFromDatabase(userId);
            cacheManager.set("userCache", userId, user);
        }
        return user;

        // 方式2：使用Function自动加载（推荐）
        return (User) cacheManager.get("userCache", userId, key -> {
            return loadFromDatabase(key);
        });
    }
}
```

---

## 架构设计

### 模块结构

```
cache-parent (根模块)
├── cache-api          # 核心接口定义
│   ├── CacheManager   # 缓存管理器接口
│   ├── Cache          # 缓存操作接口
│   ├── LocalCache     # 本地缓存接口
│   ├── RemoteCache    # 远程缓存接口
│   └── Eviction       # 缓存同步接口
│
├── cache-core         # 核心实现层
│   ├── impl/                  # 缓存实现
│   │   ├── CacheAdapter.java       # 抽象适配器
│   │   ├── SingleCache.java        # 单级缓存
│   │   └── MultiLevelCache.java    # 多级缓存
│   ├── local/                 # 本地缓存
│   │   └── CaffeineCache.java      # Caffeine实现
│   ├── remote/                # 远程缓存
│   │   └── RedisCache.java         # Redis实现
│   ├── evict/                 # 缓存同步
│   │   ├── NoneEviction.java       # 无同步
│   │   ├── RedisPubSubEviction.java # Redis Pub/Sub
│   │   └── MqClientEviction.java   # RocketMQ
│   ├── metrics/               # 监控指标
│   │   └── CacheMetricsAspect.java
│   └── serializers/           # 序列化
│       ├── RedisSerializersFactory.java
│       └── FastJsonRedisSerializer.java
│
├── cache-starter      # Spring Boot自动配置
│   ├── SpringCacheAutoConfiguration.java
│   ├── EvictionConfiguration.java
│   ├── properties/
│   │   └── CacheProperties.java
│   └── spring/                # Spring Cache集成
│       ├── SpringCacheSupport.java
│       ├── SpringCacheManager.java
│       └── SpringCacheErrorHandler.java
│
└── cache-example      # 使用示例
```

### 缓存层次结构

```
┌─────────────────────────────────────────┐
│         Application Layer               │
│  (Spring @Cacheable / CacheManager)     │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│         Cache Manager Layer             │
│  (CacheAdapter / MultiLevelCache)       │
└─────────────────┬───────────────────────┘
                  │
        ┌─────────┴─────────┐
        │                   │
┌───────▼────────┐  ┌──────▼──────────┐
│  Local Cache   │  │  Remote Cache   │
│  (Caffeine)    │  │  (Redis)        │
└────────────────┘  └─────────────────┘
```

### 数据流向

#### 读取流程（Combo模式）
```
1. Application调用get()
   ↓
2. 检查LocalCache
   ↓ (miss)
3. 分布式锁（基于Key）
   ↓
4. 双检查LocalCache
   ↓ (miss)
5. 查询RemoteCache
   ↓ (hit)
6. 回填LocalCache
   ↓
7. 返回数据
```

#### 写入流程（Combo模式）
```
1. Application调用set()
   ↓
2. 写入LocalCache
   ↓
3. 写入RemoteCache
   ↓
4. 发送Eviction消息
   ↓
5. 其他节点清理LocalCache
```

---

## 配置说明

### 完整配置项

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `caijiajia.cache.model` | 无（必填） | 缓存模式：`combo`（二级缓存）、`local`（本地缓存）、`remote`（分布式缓存） |
| `caijiajia.cache.remote` | `false` | 是否启用分布式缓存 |
| `caijiajia.cache.local` | `false` | 是否启用本地缓存 |
| `caijiajia.cache.localSize` | `1000` | 本地缓存最大对象数 |
| `caijiajia.cache.localTtl` | `300` | 本地缓存默认TTL（秒） |
| `caijiajia.cache.remoteTtl` | `3600` | 分布式缓存默认TTL（秒） |
| `caijiajia.cache.cacheNullObject` | `true` | 是否缓存空对象（防穿透） |
| `caijiajia.cache.nullCacheTtl` | `60` | 空对象缓存TTL（秒） |
| `caijiajia.cache.remoteCache.*` | 无 | CacheName到Redis的映射关系，如`caijiajia.cache.remoteCache.userCache=userRedis` |
| `caijiajia.cache.evictionType` | `none` | 缓存同步模式：`none`（不同步）、`redis`（Redis Pub/Sub）、`rocket`（RocketMQ） |
| `caijiajia.cache.evictionTopic` | 无 | 消息同步的Topic名称 |
| `caijiajia.cache.evictionRedisBeanName` | 无 | 使用Redis Pub/Sub时的Redis Bean名称 |

### 配置示例

#### 示例1：多Redis集群配置

```properties
# 用户缓存使用Redis集群A
caijiajia.cache.remoteCache.userCache=redisClusterA
redis.clients.redisClusterA.hostName=redis-a.example.com
redis.clients.redisClusterA.port=6379
redis.clients.redisClusterA.database=0
redis.clients.redisClusterA.model=COMPLEX
redis.clients.redisClusterA.redisSerializerBeanName=jacksonRedisSerializers

# 商品缓存使用Redis集群B
caijiajia.cache.remoteCache.productCache=redisClusterB
redis.clients.redisClusterB.hostName=redis-b.example.com
redis.clients.redisClusterB.port=6379
redis.clients.redisClusterB.database=1
redis.clients.redisClusterB.model=COMPLEX
redis.clients.redisClusterB.redisSerializerBeanName=jacksonRedisSerializers
```

#### 示例2：RocketMQ同步配置

```xml
<!-- 添加RocketMQ依赖 -->
<dependency>
    <groupId>cn.caijiajia.mqclient</groupId>
    <artifactId>mqclient-rocket</artifactId>
    <version>${project.release.version}</version>
</dependency>

<dependency>
    <groupId>cn.caijiajia.mqclient</groupId>
    <artifactId>mqclient-starter</artifactId>
    <version>${project.release.version}</version>
</dependency>
```

```properties
# 缓存同步配置
caijiajia.cache.evictionType=rocket
caijiajia.cache.evictionTopic=cache-eviction-topic

# RocketMQ配置
caijiajia.aliyun.model=!VAULT
caijiajia.mq.rocketmq.accessKey=YOUR_ACCESS_KEY
caijiajia.mq.rocketmq.secretKey=YOUR_SECRET_KEY
caijiajia.mq.rocketmq.namesrvAddr=http://your-rocketmq-server:80

# 订阅的Topic开启广播模式
caijiajia.mq.rocketmq.messageMode.cache-eviction-topic=BROADCASTING
```

> 详细配置请参考：[redis-starter配置文档](http://wiki.caijj.net/pages/viewpage.action?pageId=E1.1.2) 和 [RocketMQ配置文档](http://wiki.caijj.net/pages/viewpage.action?pageId=77451126)

#### 示例3：Redis Pub/Sub同步配置

```properties
# 使用Redis Pub/Sub进行缓存同步
caijiajia.cache.evictionType=redis
caijiajia.cache.evictionRedisBeanName=evictionRedis

# 专用Redis实例用于Pub/Sub
redis.clients.evictionRedis.hostName=localhost
redis.clients.evictionRedis.port=6379
redis.clients.evictionRedis.database=15
redis.clients.evictionRedis.model=SIMPLE
```

---

## 使用方式

### 编程式调用

#### 基本操作

```java
@Service
public class UserService {

    @Autowired
    private CacheManager cacheManager;

    // 1. 基础Get/Set
    public User getUserBasic(String userId) {
        User user = (User) cacheManager.get("userCache", userId);
        if (user == null) {
            user = userRepository.findById(userId);
            cacheManager.set("userCache", userId, user);
        }
        return user;
    }

    // 2. 使用Function自动加载（推荐）
    public User getUserWithFunction(String userId) {
        return (User) cacheManager.get("userCache", userId, key -> {
            System.out.println("缓存未命中，从数据库加载: " + key);
            return userRepository.findById(key);
        });
    }

    // 3. 自定义TTL
    public void saveUser(User user) {
        // 缓存1小时
        cacheManager.set("userCache", user.getId(), user, 3600);
    }

    // 4. 控制是否缓存空对象
    public User getUserWithNullControl(String userId) {
        return (User) cacheManager.get("userCache", userId,
            key -> userRepository.findById(key),
            false  // 不缓存空对象
        );
    }

    // 5. 清除缓存
    public void deleteUser(String userId) {
        userRepository.deleteById(userId);
        cacheManager.evict("userCache", userId);
    }

    // 6. 批量清除
    public void deleteUsers(String... userIds) {
        for (String id : userIds) {
            userRepository.deleteById(id);
        }
        cacheManager.evict("userCache", userIds);
    }
}
```

#### 防缓存穿透示例

```java
@Service
public class ProductService {

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private ProductRepository productRepository;

    /**
     * 自动缓存空对象，防止缓存穿透
     */
    public Product getProduct(String productId) {
        return (Product) cacheManager.get("productCache", productId, key -> {
            Product product = productRepository.findById(key);
            // 即使product为null，也会被缓存（默认60秒）
            // 避免恶意请求反复查询不存在的数据
            return product;
        });
    }

    /**
     * 不缓存空对象
     */
    public Product getProductNoCacheNull(String productId) {
        return (Product) cacheManager.get("productCache", productId,
            key -> productRepository.findById(key),
            false  // 不缓存空对象
        );
    }
}
```

#### 多CacheName映射不同Redis

```java
@Configuration
public class CacheConfig {
    // 配置文件中设置映射关系
    // caijiajia.cache.remoteCache.userCache=userRedis
    // caijiajia.cache.remoteCache.productCache=productRedis
}

@Service
public class MultiRedisService {

    @Autowired
    private CacheManager cacheManager;

    public void testMultiRedis() {
        // 存储到userRedis
        cacheManager.set("userCache", "user1", new User());

        // 存储到productRedis
        cacheManager.set("productCache", "product1", new Product());
    }
}
```

### Spring Cache注解

#### 基本注解使用

```java
@Service
public class PersonService {

    /**
     * @Cacheable：查询缓存，未命中时执行方法并缓存结果
     *
     * cacheNames: 缓存名称（映射到配置的Redis）
     * key: 缓存Key（支持SpEL表达式）
     */
    @Cacheable(cacheNames = "personCache", key = "#personId")
    public Person getPerson(String personId) {
        System.out.println("从数据库加载: " + personId);
        return personRepository.findById(personId);
    }

    /**
     * @CachePut：更新缓存（总是执行方法并更新缓存）
     */
    @CachePut(cacheNames = "personCache", key = "#person.id")
    public Person updatePerson(Person person) {
        System.out.println("更新数据库: " + person.getId());
        return personRepository.save(person);
    }

    /**
     * @CacheEvict：删除缓存
     */
    @CacheEvict(cacheNames = "personCache", key = "#personId")
    public void deletePerson(String personId) {
        System.out.println("删除数据库: " + personId);
        personRepository.deleteById(personId);
    }

    /**
     * @CacheEvict：清空整个缓存
     */
    @CacheEvict(cacheNames = "personCache", allEntries = true)
    public void deleteAllPersons() {
        personRepository.deleteAll();
    }
}
```

#### 防缓存击穿（sync=true）

```java
@Service
public class HotDataService {

    /**
     * sync = true：同一key只有一个线程执行方法，其他线程等待
     * 防止热点数据缓存失效时的缓存击穿（大量请求同时访问数据库）
     */
    @Cacheable(cacheNames = "hotDataCache", key = "#dataId", sync = true)
    public HotData getHotData(String dataId) {
        System.out.println("高并发场景下只有一个线程会执行这里");
        // 模拟耗时操作
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return hotDataRepository.findById(dataId);
    }
}
```

#### 条件缓存

```java
@Service
public class ConditionalCacheService {

    /**
     * condition：满足条件才缓存
     */
    @Cacheable(cacheNames = "userCache", key = "#userId",
               condition = "#userId != null && #userId.length() > 0")
    public User getUser(String userId) {
        return userRepository.findById(userId);
    }

    /**
     * unless：满足条件则不缓存
     * 例如：不缓存null结果
     */
    @Cacheable(cacheNames = "userCache", key = "#userId",
               unless = "#result == null")
    public User getUserNotNull(String userId) {
        return userRepository.findById(userId);
    }

    /**
     * 组合使用
     */
    @Cacheable(cacheNames = "userCache", key = "#userId",
               condition = "#userId != null",
               unless = "#result == null || #result.status == 'DELETED'")
    public User getUserAdvanced(String userId) {
        return userRepository.findById(userId);
    }
}
```

#### 复杂Key表达式

```java
@Service
public class ComplexKeyService {

    /**
     * 使用多个参数组合作为Key
     */
    @Cacheable(cacheNames = "queryCache",
               key = "#userId + ':' + #type + ':' + #status")
    public List<Order> getOrders(String userId, String type, String status) {
        return orderRepository.findByUserIdAndTypeAndStatus(userId, type, status);
    }

    /**
     * 使用对象属性作为Key
     */
    @Cacheable(cacheNames = "searchCache",
               key = "#query.keyword + ':' + #query.page + ':' + #query.size")
    public SearchResult search(SearchQuery query) {
        return searchService.search(query);
    }

    /**
     * 使用方法名作为Key的一部分
     */
    @Cacheable(cacheNames = "dataCache",
               key = "#root.methodName + ':' + #id")
    public Data getData(String id) {
        return dataRepository.findById(id);
    }
}
```

#### 组合注解

```java
@Service
public class CombinedAnnotationService {

    /**
     * @Caching：组合多个缓存操作
     */
    @Caching(
        cacheable = {
            @Cacheable(cacheNames = "userCache", key = "#user.id"),
            @Cacheable(cacheNames = "userEmailCache", key = "#user.email")
        }
    )
    public User getUserByIdOrEmail(User user) {
        return userRepository.findByIdOrEmail(user.getId(), user.getEmail());
    }

    /**
     * 更新时同时清除多个缓存
     */
    @Caching(
        put = {
            @CachePut(cacheNames = "userCache", key = "#user.id")
        },
        evict = {
            @CacheEvict(cacheNames = "userListCache", allEntries = true),
            @CacheEvict(cacheNames = "userStatsCache", key = "'total'")
        }
    )
    public User updateUser(User user) {
        return userRepository.save(user);
    }
}
```

---

## 多级缓存策略

### Combo模式工作原理

Combo模式实现了L1（本地Caffeine）+ L2（远程Redis）的二级缓存架构：

#### 读取策略
```
1. 检查L1（本地缓存）
   └─ 命中 → 直接返回
   └─ 未命中 ↓

2. 获取分布式锁（基于Key）
   └─ 防止缓存击穿 ↓

3. 双重检查L1
   └─ 防止锁等待期间其他线程已加载 ↓

4. 查询L2（远程缓存）
   └─ 命中 → 回填L1 → 返回
   └─ 未命中 ↓

5. 执行Function加载数据
   └─ 写入L1 → 写入L2 → 返回
```

#### 写入策略
```
1. 写入L1（本地缓存）
2. 写入L2（远程缓存）
3. 发送Eviction消息（如果启用）
   └─ 其他节点收到消息后清理L1
```

#### 删除策略
```
1. 删除L2（远程缓存）
2. 删除本地L1
3. 发送Eviction消息
   └─ 其他节点清理L1
```

### 性能优势

| 场景 | 无缓存 | 仅Redis | Combo模式 |
|------|--------|---------|-----------|
| 本地查询延迟 | 50ms | 1-2ms | 0.01ms |
| 跨区域查询延迟 | 200ms | 10-50ms | 0.01ms（L1命中） |
| QPS承载能力 | 1,000 | 10,000 | 100,000+ |
| 网络流量 | 高 | 高 | 低（L1命中时无网络请求） |

### TTL配置策略

```properties
# 建议配置：L1 TTL < L2 TTL
caijiajia.cache.localTtl=300      # 5分钟（快速释放内存）
caijiajia.cache.remoteTtl=3600    # 1小时（减少数据库压力）
```

**原理说明：**
- L1缓存失效后，L2仍可能命中，避免数据库查询
- L1快速过期，保证内存不被长期占用
- L2长期缓存，保护数据库

---

## 缓存同步机制

### 为什么需要缓存同步？

在分布式环境下，多个应用节点都有本地缓存（L1）：

```
[Node A]  [Node B]  [Node C]
   L1        L1        L1
    └────────┴────────┘
           Redis L2
```

**问题场景：**
1. Node A更新数据并写入Redis
2. Node B、Node C的本地缓存（L1）仍是旧数据
3. 导致短期内数据不一致

**解决方案：**
Node A更新数据后，发送消息通知其他节点清理本地缓存。

### 三种同步策略对比

| 策略 | 适用场景 | 优点 | 缺点 | 配置 |
|------|----------|------|------|------|
| **NONE** | 单机或仅使用Redis | 无额外依赖，配置简单 | 不支持多级缓存 | `caijiajia.cache.evictionType=none` |
| **REDIS** | 小规模集群（<10节点） | 配置简单，无需额外MQ | 性能不如RocketMQ，广播可靠性一般 | `caijiajia.cache.evictionType=redis` |
| **ROCKET** | 生产环境推荐 | 高性能，高可靠性，广播模式 | 需要RocketMQ依赖 | `caijiajia.cache.evictionType=rocket` |

### NONE模式配置

```properties
# 不进行缓存同步（默认）
caijiajia.cache.evictionType=none
```

**适用场景：**
- 单机应用
- 仅使用Remote模式（无本地缓存）
- 对数据一致性要求不高

### REDIS Pub/Sub模式配置

```properties
# 使用Redis发布订阅进行同步
caijiajia.cache.evictionType=redis
caijiajia.cache.evictionRedisBeanName=evictionRedis

# Redis配置
redis.clients.evictionRedis.hostName=localhost
redis.clients.evictionRedis.port=6379
redis.clients.evictionRedis.database=15
redis.clients.evictionRedis.model=SIMPLE
```

**工作原理：**
```
Node A: evict("userCache", "user1")
   ↓
发布消息到Redis Channel: "cache-eviction"
   ↓
Node B、Node C订阅并接收消息
   ↓
清理本地缓存：localCache.evict("userCache", "user1")
```

**优点：**
- 配置简单，利用现有Redis
- 无需额外组件

**缺点：**
- Redis Pub/Sub不保证消息可靠性（节点宕机时可能丢失）
- 大量消息时可能影响Redis性能

### ROCKET MQ模式配置（推荐）

```xml
<!-- 添加依赖 -->
<dependency>
    <groupId>cn.caijiajia.mqclient</groupId>
    <artifactId>mqclient-rocket</artifactId>
    <version>${project.release.version}</version>
</dependency>

<dependency>
    <groupId>cn.caijiajia.mqclient</groupId>
    <artifactId>mqclient-starter</artifactId>
    <version>${project.release.version}</version>
</dependency>
```

```properties
# 缓存同步配置
caijiajia.cache.evictionType=rocket
caijiajia.cache.evictionTopic=cache-eviction-topic

# RocketMQ配置
caijiajia.aliyun.model=!VAULT
caijiajia.mq.rocketmq.accessKey=YOUR_ACCESS_KEY
caijiajia.mq.rocketmq.secretKey=YOUR_SECRET_KEY
caijiajia.mq.rocketmq.namesrvAddr=http://your-rocketmq-server:80

# 重要：订阅的Topic必须开启广播模式
caijiajia.mq.rocketmq.messageMode.cache-eviction-topic=BROADCASTING
```

**工作原理：**
```
Node A: evict("userCache", "user1")
   ↓
发送消息到RocketMQ Topic: "cache-eviction-topic"
   ↓
RocketMQ广播消息到所有消费者（Node B、Node C...）
   ↓
每个节点接收消息并清理本地缓存
```

**优点：**
- 高性能、高可靠性
- 支持消息持久化和重试
- 广播模式保证所有节点接收

**注意事项：**
- 必须使用广播模式（BROADCASTING），不能用集群模式（CLUSTERING）
- Topic需要提前创建

---

## 高级特性

### 1. 缓存穿透防护

**什么是缓存穿透？**
恶意请求查询不存在的数据，缓存和数据库都没有，导致每次请求都打到数据库。

**解决方案：缓存空对象**

```java
// 默认启用空对象缓存
@Autowired
private CacheManager cacheManager;

public User getUser(String userId) {
    return (User) cacheManager.get("userCache", userId, key -> {
        User user = userRepository.findById(key);
        // 即使user为null，也会被缓存60秒（可配置）
        return user;
    });
}
```

**配置：**
```properties
# 是否缓存空对象（默认true）
caijiajia.cache.cacheNullObject=true

# 空对象缓存时间（默认60秒）
caijiajia.cache.nullCacheTtl=60
```

### 2. 缓存雪崩防护

**什么是缓存雪崩？**
大量缓存同时过期，导致所有请求同时访问数据库，造成数据库压力激增。

**解决方案：TTL随机化**

框架自动在TTL基础上添加±5秒的随机偏移：

```java
// RedisCache.java
long actualTtl = ttl + ThreadLocalRandom.current().nextInt(-5, 5);
```

**配置：**
```properties
# 设置基础TTL，框架自动添加随机偏移
caijiajia.cache.remoteTtl=3600  # 实际TTL：3595~3605秒
```

### 3. 缓存击穿防护

**什么是缓存击穿？**
热点数据缓存过期瞬间，大量并发请求同时访问数据库。

**解决方案1：分布式锁（编程式）**

框架自动实现基于Key的分布式锁：

```java
// CacheAdapter.java
Object lock = keyLock.computeIfAbsent(lockKey, k -> new Object());
synchronized (lock) {
    // 双重检查
    value = localCache.get(cacheName, key);
    if (value == null) {
        value = remoteCache.get(cacheName, key);
        // 只有一个线程会执行到这里
    }
}
```

**解决方案2：sync=true（注解式）**

```java
@Cacheable(cacheNames = "hotDataCache", key = "#id", sync = true)
public HotData getHotData(String id) {
    // 同一key只有一个线程执行，其他线程等待
    return hotDataRepository.findById(id);
}
```

### 4. 多Redis集群支持

不同业务模块可以使用不同的Redis集群：

```properties
# 用户数据使用Redis集群A
caijiajia.cache.remoteCache.userCache=redisClusterA
redis.clients.redisClusterA.hostName=redis-a.example.com

# 商品数据使用Redis集群B
caijiajia.cache.remoteCache.productCache=redisClusterB
redis.clients.redisClusterB.hostName=redis-b.example.com

# 订单数据使用Redis集群C
caijiajia.cache.remoteCache.orderCache=redisClusterC
redis.clients.redisClusterC.hostName=redis-c.example.com
```

**使用：**
```java
cacheManager.set("userCache", "user1", user);      // 存储到redisClusterA
cacheManager.set("productCache", "prod1", product); // 存储到redisClusterB
cacheManager.set("orderCache", "order1", order);    // 存储到redisClusterC
```

### 5. 自定义序列化

#### 使用FastJSON（推荐）

```java
@Configuration
public class RedisSerializerConfig {
    @Bean
    public RedisSerializers jacksonRedisSerializers() {
        return RedisSerializersFactory.getSerializers(SerializerType.FAST_JSON);
    }
}
```

#### 使用Jackson

```java
@Configuration
public class RedisSerializerConfig {
    @Bean
    public RedisSerializers jacksonRedisSerializers() {
        return RedisSerializersFactory.getSerializers(SerializerType.JACKSON);
    }
}
```

#### 自定义序列化器

```java
@Configuration
public class CustomSerializerConfig {

    @Bean
    public RedisSerializers customRedisSerializers() {
        return new RedisSerializers() {
            @Override
            public RedisSerializer<?> keySerializer() {
                return new StringRedisSerializer();
            }

            @Override
            public RedisSerializer<?> valueSerializer() {
                // 实现自定义序列化逻辑
                return new MyCustomSerializer();
            }

            @Override
            public RedisSerializer<?> hashKeySerializer() {
                return new StringRedisSerializer();
            }

            @Override
            public RedisSerializer<?> hashValueSerializer() {
                return new MyCustomSerializer();
            }
        };
    }
}
```

---

## 性能监控

### Prometheus指标集成

框架自动导出以下Prometheus指标：

#### 1. 缓存请求统计

```
cache_request_total{cache_name="userCache", type="ALL"} 10000
cache_request_total{cache_name="userCache", type="ALL_HIT"} 8500
cache_request_total{cache_name="userCache", type="LOCAL"} 8500
cache_request_total{cache_name="userCache", type="LOCAL_HIT"} 7500
cache_request_total{cache_name="userCache", type="REMOTE"} 1000
cache_request_total{cache_name="userCache", type="REMOTE_HIT"} 900
```

**计算缓存命中率：**
```
总命中率 = ALL_HIT / ALL
L1命中率 = LOCAL_HIT / ALL
L2命中率 = REMOTE_HIT / (ALL - LOCAL_HIT)
```

#### 2. 缓存操作计数

```
cache_set_total{cache_name="userCache", cache_type="LOCAL"} 500
cache_set_total{cache_name="userCache", cache_type="REMOTE"} 500
cache_delete_total{cache_name="userCache", cache_type="LOCAL"} 100
cache_delete_total{cache_name="userCache", cache_type="REMOTE"} 100
cache_evict_total{cache_name="userCache"} 100
```

#### 3. 缓存延迟

```
# 缓存请求延迟（毫秒）
cache_request_millis{cache_name="userCache", quantile="0.5"} 0.5
cache_request_millis{cache_name="userCache", quantile="0.9"} 2.0
cache_request_millis{cache_name="userCache", quantile="0.99"} 10.0

# Function执行延迟（缓存未命中时）
cache_function_millis{cache_name="userCache", quantile="0.5"} 50
cache_function_millis{cache_name="userCache", quantile="0.9"} 100
cache_function_millis{cache_name="userCache", quantile="0.99"} 200
```

### Grafana监控面板

推荐监控指标：

#### 1. 缓存命中率面板

```promql
# 总体命中率
sum(rate(cache_request_total{type="ALL_HIT"}[5m]))
/
sum(rate(cache_request_total{type="ALL"}[5m]))

# L1命中率
sum(rate(cache_request_total{type="LOCAL_HIT"}[5m]))
/
sum(rate(cache_request_total{type="ALL"}[5m]))
```

#### 2. QPS面板

```promql
# 每秒请求数
sum(rate(cache_request_total{type="ALL"}[5m])) by (cache_name)
```

#### 3. 延迟面板

```promql
# P99延迟
cache_request_millis{quantile="0.99"}
```

---

## 最佳实践

### 1. 缓存模式选择

| 业务场景 | 推荐模式 | 原因 |
|----------|----------|------|
| 高并发读，低写入 | COMBO | 最大化性能，减少Redis压力 |
| 分布式应用，一致性要求高 | REMOTE | 保证数据一致性 |
| 单机应用 | LOCAL | 性能最优，配置简单 |
| 跨地域部署 | COMBO | 减少跨区域网络延迟 |

### 2. TTL设置建议

```properties
# 静态数据（配置、字典等）
caijiajia.cache.remoteTtl=86400  # 24小时

# 用户会话数据
caijiajia.cache.localTtl=600     # 10分钟
caijiajia.cache.remoteTtl=3600   # 1小时

# 热点数据
caijiajia.cache.localTtl=300     # 5分钟
caijiajia.cache.remoteTtl=1800   # 30分钟

# 空对象（防穿透）
caijiajia.cache.nullCacheTtl=60  # 1分钟
```

### 3. CacheName命名规范

```java
// 推荐格式：业务模块:实体类型
"user:profile"        // 用户资料
"product:detail"      // 商品详情
"order:list"          // 订单列表
"config:system"       // 系统配置

// 不推荐
"cache1"              // 无意义命名
"data"                // 过于通用
"userproductorder"    // 混乱的命名
```

### 4. Key设计规范

```java
// 推荐格式：实体ID或业务标识
cacheManager.get("user:profile", "user123");
cacheManager.get("product:detail", "SKU-789456");

// 组合Key（使用分隔符）
cacheManager.get("order:list", "user123:2024:pending");

// Spring Cache注解
@Cacheable(cacheNames = "user:profile", key = "#userId")
@Cacheable(cacheNames = "order:list", key = "#userId + ':' + #year + ':' + #status")
```

### 5. 避免大对象缓存

```java
// 不推荐：缓存整个列表
@Cacheable(cacheNames = "orderCache", key = "'all'")
public List<Order> getAllOrders() {
    return orderRepository.findAll();  // 可能返回10000+条记录
}

// 推荐：分页缓存
@Cacheable(cacheNames = "orderCache", key = "'page:' + #page + ':' + #size")
public Page<Order> getOrders(int page, int size) {
    return orderRepository.findAll(PageRequest.of(page, size));
}

// 推荐：单个对象缓存
@Cacheable(cacheNames = "orderCache", key = "#orderId")
public Order getOrder(String orderId) {
    return orderRepository.findById(orderId);
}
```

---

## 常见问题

### Q1: COMBO模式下数据不一致怎么办？

**原因：**
多节点本地缓存未同步。

**解决方案：**
1. 配置缓存同步机制（ROCKET或REDIS）

```properties
caijiajia.cache.evictionType=rocket
caijiajia.cache.evictionTopic=cache-eviction-topic
caijiajia.mq.rocketmq.messageMode.cache-eviction-topic=BROADCASTING
```

2. 确保RocketMQ使用广播模式（BROADCASTING），不是集群模式（CLUSTERING）

### Q2: 缓存命中率很低怎么办？

**排查步骤：**

1. 检查TTL是否过短

```properties
# 增加TTL
caijiajia.cache.localTtl=600
caijiajia.cache.remoteTtl=3600
```

2. 检查缓存容量是否不足

```properties
# 增加本地缓存容量
caijiajia.cache.localSize=10000
```

3. 通过Prometheus查看指标

```promql
# L1命中率
sum(rate(cache_request_total{type="LOCAL_HIT"}[5m]))
/
sum(rate(cache_request_total{type="ALL"}[5m]))
```

### Q3: 如何批量删除缓存？

```java
// 方式1：使用evict方法（推荐）
cacheManager.evict("userCache", "user1", "user2", "user3");

// 方式2：循环删除
for (String userId : userIds) {
    cacheManager.evict("userCache", userId);
}
```

---

## 技术支持

- **Wiki文档**: http://wiki.caijj.net/
- **Redis配置**: http://wiki.caijj.net/pages/viewpage.action?pageId=E1.1.2
- **RocketMQ配置**: http://wiki.caijj.net/pages/viewpage.action?pageId=77451126

---
