# Sequence Starter

基于 Redis 的分布式序列号生成服务,提供递增序列、日批次序列和雪花算法三种生成策略,支持 Spring Boot 自动配置和集群部署。

## 使用场景

分布式序列号生成适用于以下场景:

- **订单编号生成**:电商订单、交易流水等需要全局唯一递增编号
- **业务流水号**:各类业务单据的唯一标识符
- **日批次编号**:每日重置的批次号,如文件批次、处理批次
- **分布式唯一 ID**:使用雪花算法生成全局唯一的分布式 ID
- **多租户场景**:不同业务线独立的序列号管理

## 特性

- ✅ **三种生成策略**:递增序列、日批次序列、雪花算法
- ✅ **原子性保证**:基于 Redis Lua 脚本,确保序列号生成的原子性
- ✅ **动态配置**:支持运行时动态获取 Redis 配置
- ✅ **故障转移**:自动重试和连接切换机制
- ✅ **Spring Boot 集成**:提供 Spring Boot Starter,开箱即用
- ✅ **指标监控**:内置指标采集,支持性能监控
- ✅ **连接池管理**:智能连接复用,降低资源开销

## 快速开始

### 依赖引入

在项目的 `pom.xml` 中添加依赖:

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>sequence-starter</artifactId>
    <version>${project.release.version}</version>
</dependency>
```

### 配置

在 `application.properties` 或 `application.yml` 中配置:

```properties
# 应用名称（必需,用于序列号绑定）
spring.application.name=your-application

# 启用序列号服务（默认:true）
caijiajia.sequence.enable=true

# 雪花算法配置（可选）
caijiajia.sequence.snowflake.enabled=true
caijiajia.sequence.snowflake.max.vibration.offset=1
caijiajia.sequence.snowflake.max.tolerate.time.difference.milliseconds=500
```

**说明**:
- 系统会自动从序列服务获取 Redis 连接信息,无需手动配置 Redis 地址
- 支持 Redis 单机和集群模式
- Redis 密码支持 RSA 加密

## 基本使用

### 1. 递增序列（NORMAL）

适用于需要全局唯一、持续递增的场景,如订单号、交易流水号。

```java
import cn.caijiajia.sequence.client.SequenceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    private SequenceClient sequenceClient;

    public String createOrder() {
        // 获取递增序列号
        long seqNum = sequenceClient.getNormalSeqNum("orderNo");
        String orderNo = "ORD" + seqNum;

        System.out.println("订单号: " + orderNo);
        // 输出: ORD1, ORD2, ORD3, ... (永久递增)

        return orderNo;
    }
}
```

**特点**:
- 全局唯一,永不重置
- 单调递增,保证顺序性

### 2. 日批次序列（BATCH）

适用于需要按日期分组的场景,每天从 1 开始重新计数。

```java
import cn.caijiajia.sequence.client.SequenceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class BatchService {

    @Autowired
    private SequenceClient sequenceClient;

    public String generateBatchNo() {
        // 获取日批次序列号
        Map<String, Object> result = sequenceClient.getBatchSeqNum("batchNo");

        String date = (String) result.get("date");      // 格式: 2025-10-31
        Long value = (Long) result.get("value");        // 当日序号: 1, 2, 3...

        String batchNo = "BATCH" + date.replace("-", "") + "-" + value;
        System.out.println("批次号: " + batchNo);
        // 输出: BATCH20251031-1, BATCH20251031-2, ...
        // 次日: BATCH20251101-1, BATCH20251101-2, ...

        return batchNo;
    }
}
```

**特点**:
- 每天自动重置为 1
- 返回日期和序号,便于按日期查询
- 适合日报表、日批次处理

### 3. 雪花算法（Snowflake）

适用于分布式系统需要全局唯一 ID 的场景,无需中心协调。

```java
import cn.caijiajia.sequence.snowflake.SnowflakeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private SnowflakeGenerator snowflakeGenerator;

    public Long createUserId() {
        // 生成雪花 ID
        Long userId = snowflakeGenerator.generateKey();

        System.out.println("用户 ID: " + userId);
        // 输出: 17-19 位长整型数字（当前为 17 位,2038 年后为 19 位）

        return userId;
    }
}
```

**特点**:
- 64 位长整型,全局唯一
- 时间戳 + Worker ID + 序列号组成
- 支持最多 4096 个工作节点（12 位 Worker ID）
- 每毫秒每节点可生成 4096 个 ID（12 位序列号）
- 自动注册 Worker 并定期续约（每 2 分钟）
- Epoch 起始时间:2020-09-01

## API 说明

### SequenceClient

主要服务类,提供序列号生成 API。

| API | 参数 | 返回值 | 说明 |
|-----|------|--------|------|
| `getNormalSeqNum(String seqName)` | seqName: 序列名称 | `long` | 获取递增序列号 |
| `getBatchSeqNum(String seqName)` | seqName: 序列名称 | `Map<String, Object>` | 获取日批次序列号,包含 `date` 和 `value` |

**异常处理**:
- 当序列号达到最大值时,抛出 `SequenceException`
- 当 Redis 连接失败时,会自动重试并切换数据源

### SnowflakeGenerator

雪花算法 ID 生成器（需启用配置）。

| API | 参数 |返回值 | 说明 |
|-----|------|--------|------|
| `generateKey()` | 无 | `Long` | 生成 64 位雪花 ID |

**配置参数**:

```properties
# 启用雪花算法
caijiajia.sequence.snowflake.enabled=true

# 最大容忍时钟回拨时间（毫秒,默认 500）
caijiajia.sequence.snowflake.max.tolerate.time.difference.milliseconds=500

# 最大振动偏移量（默认 1）
caijiajia.sequence.snowflake.max.vibration.offset=1
```

## 高级特性

### 动态数据源

系统会在运行时从中心序列服务动态获取 Redis 配置,支持:

- **懒加载**:首次调用时才建立连接
- **连接复用**:同一序列名复用 Redis 客户端
- **故障转移**:自动切换可用的 Redis 实例
- **配置刷新**:支持动态更新 Redis 连接信息

### 原子性保证

使用 Redis Lua 脚本确保序列号生成的原子性:

**递增序列脚本**（`getNormalSeqNum.lua`）:
```lua
local maxSeqNumStr = redis.pcall("HGET", KEYS[1], "max")
if type(maxSeqNumStr) == 'boolean' and maxSeqNumStr == false then
    return nil
end
local maxSeqNum = tonumber(maxSeqNumStr)
local seqNum = redis.pcall("HINCRBY", KEYS[1], "cur", 1)
if seqNum <= maxSeqNum then
    return seqNum
else
    return nil
end
```

**日批次序列脚本**（`getBatchSeqNum.lua`）:
- 自动检查日期变化
- 跨天时自动重置序号为 1
- 返回当前日期和序号

### Worker 注册与续约（雪花算法）

启用雪花算法时,系统会:

1. **启动注册**:应用启动时向中心服务注册 Worker ID
2. **定期续约**:每 2 分钟发送心跳保持 Worker 有效性
3. **优雅关闭**:应用停机时自动释放 Worker ID

### 指标监控

系统自动采集以下指标（通过 metrics-starter）:

- **请求次数**:序列号请求总数
- **响应时间**:序列号生成耗时
- **错误次数**:生成失败次数
- **连接状态**:Redis 连接池状态

## 项目结构

```
sequence-starter/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/cn/caijiajia/sequence/
    │   │   ├── autoconfiguration/
    │   │   │   ├── SequenceAutoConfiguration.java      # Spring Boot 自动配置
    │   │   │   ├── AutoConfigurationUtils.java         # Lua 脚本加载工具
    │   │   │   └── SequenceConstant.java               # 版本信息
    │   │   ├── client/
    │   │   │   ├── SequenceClient.java                 # 主服务类
    │   │   │   ├── SeqType.java                        # 序列类型枚举
    │   │   │   └── SequenceException.java              # 自定义异常
    │   │   └── snowflake/
    │   │       └── SnowflakeGenerator.java             # 雪花算法实现
    │   └── resources/
    │       ├── META-INF/spring.factories               # 自动配置注册
    │       ├── getNormalSeqNum.lua                     # 递增序列脚本
    │       └── getBatchSeqNum.lua                      # 日批次序列脚本
    └── test/
        └── java/cn/caijiajia/sequence/
            ├── SequenceTestApp.java                    # 测试应用
            ├── SnowflakeTest.java                      # 雪花算法测试
            └── LocalTest.java                          # 本地测试
```

## 技术栈

- **Java 8+**
- **Spring Boot 2.x**
- **Redis**（Jedis 客户端）
- **Lua 脚本**
- **Google Guava**
- **Lombok**

## 注意事项

1. **序列名称规划**:不同业务使用不同的序列名称,避免冲突
2. **最大值设置**:递增序列需在配置中心设置合理的最大值,防止溢出
3. **时钟同步**:使用雪花算法时,确保服务器时钟同步,避免时钟回拨
4. **Worker ID 限制**:雪花算法最多支持 4096 个 Worker,超过后无法注册
5. **Redis 依赖**:序列号生成依赖 Redis 可用性,建议使用 Redis 集群
6. **异常处理**:业务代码需捕获 `SequenceException`,处理序列号生成失败的情况

## 示例代码

完整的使用示例:

```java
import cn.caijiajia.sequence.client.SequenceClient;
import cn.caijiajia.sequence.client.SequenceException;
import cn.caijiajia.sequence.snowflake.SnowflakeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class SequenceExampleService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired(required = false)
    private SnowflakeGenerator snowflakeGenerator;

    /**
     * 生成订单号（递增序列）
     */
    public String generateOrderNo() {
        try {
            long seqNum = sequenceClient.getNormalSeqNum("orderNo");
            return String.format("ORD%010d", seqNum);
        } catch (SequenceException e) {
            // 处理序列号生成失败
            throw new RuntimeException("订单号生成失败", e);
        }
    }

    /**
     * 生成文件批次号（日批次序列）
     */
    public String generateFileBatchNo() {
        try {
            Map<String, Object> result = sequenceClient.getBatchSeqNum("fileBatchNo");
            String date = (String) result.get("date");
            Long value = (Long) result.get("value");
            return String.format("FILE%s%04d", date.replace("-", ""), value);
        } catch (SequenceException e) {
            throw new RuntimeException("批次号生成失败", e);
        }
    }

    /**
     * 生成用户 ID（雪花算法）
     */
    public Long generateUserId() {
        if (snowflakeGenerator == null) {
            throw new IllegalStateException("雪花算法未启用");
        }
        return snowflakeGenerator.generateKey();
    }
}
```

## 常见问题

### Q1: 序列号会重复吗？

不会。基于 Redis Lua 脚本的原子操作,确保在分布式环境下序列号全局唯一。

### Q2: Redis 故障时如何处理？

系统内置重试机制和故障转移,会自动切换到可用的 Redis 实例。如果所有实例都不可用,会抛出异常。

### Q3: 雪花算法的 Worker ID 如何分配？

应用启动时自动向中心服务注册获取 Worker ID,系统保证 Worker ID 的唯一性。

### Q4: 如何监控序列号服务的性能？

集成 metrics-starter 后,可通过监控平台查看请求次数、响应时间等指标。

### Q5: 是否支持自定义序列号格式？

可以。获取序列号后,在业务代码中拼接前缀、日期等信息,生成自定义格式。
