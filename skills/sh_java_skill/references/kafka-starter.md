## 配置说明

kafka-starter 使用配置前缀 `caijiajia.kafka`，支持多集群配置。每个集群需指定一个别名 `clusterName`，用于在代码中区分向哪个集群发送或订阅消息。

### 基础配置示例

```properties
# 全局开关：若不希望启用 Kafka 功能，设置为 false
caijiajia.kafka.enabled=true

# 集群 1 配置（别名：logKafka）
caijiajia.kafka.clusters.c1.clusterName=logKafka
caijiajia.kafka.clusters.c1.bootstrapServers=kafka-broker1:9092,kafka-broker2:9092
caijiajia.kafka.clusters.c1.authEnabled=false  # 建议设置为 false，无需账号认证（9092 端口）

# 集群 2 配置（别名：bizKafka）
caijiajia.kafka.clusters.c2.clusterName=bizKafka
caijiajia.kafka.clusters.c2.bootstrapServers=kafka-broker3:9092
caijiajia.kafka.clusters.c2.authEnabled=false
```

**重要说明**：
- 同一个集群的所有配置使用相同的配置前缀（如 `c1`、`c2`）
- 运维一般提供 9092 端口，无需账号认证（推荐）
- 若集群地址端口是 9094，则需要设置 `authEnabled=true` 并配置用户名密码

### 认证配置（9094 端口，不推荐）

```properties
caijiajia.kafka.clusters.c1.authEnabled=true
caijiajia.kafka.clusters.c1.username=${运维申请}
caijiajia.kafka.clusters.c1.password=${运维申请}
caijiajia.kafka.clusters.c1.securityProtocol=SASL_PLAINTEXT
caijiajia.kafka.clusters.c1.saslMechanism=SCRAM-SHA-256
```

### Producer 调优参数

```properties
# 生产者配置
caijiajia.kafka.clusters.c1.bufferMemory=104857600  # 默认 100MB
caijiajia.kafka.clusters.c1.batchSize=32768  # 默认 32KB，根据消息体大小调节
caijiajia.kafka.clusters.c1.acks=1  # 0=无需确认，1=主节点确认（推荐），all=全部副本确认
caijiajia.kafka.clusters.c1.lingerMs=300  # 每条消息在缓存中的最长时间（毫秒）
caijiajia.kafka.clusters.c1.compressType=gzip  # 压缩算法：gzip（高压缩比）/snappy/lz4
caijiajia.kafka.clusters.c1.maxBlockMillis=30000  # 最大阻塞时间
caijiajia.kafka.clusters.c1.maxRetries=3  # 发送失败最大重试次数
```

**压缩算法选择**：
- `gzip`：压缩比最高、CPU 损耗最高、压缩和解压慢
- `snappy`：压缩比适中、CPU 最低
- `lz4`：与 snappy 性能差不多、压缩比最高、CPU 比 snappy 高些

### Consumer 调优参数

```properties
# 消费者基础配置
caijiajia.kafka.clusters.c1.groupIds.${topic}=${groupId}  # Topic 对应的消费组
caijiajia.kafka.clusters.c1.concurrencies.${topic}=5  # 默认每个 Pod 5 个并发消费
caijiajia.kafka.clusters.c1.enableAutoCommit=true  # 自动提交 offset（建议使用默认值）
caijiajia.kafka.clusters.c1.autoCommitIntervalMillis=3000  # 自动提交间隔时间
caijiajia.kafka.clusters.c1.offsetReset=latest  # earliest/latest

# 消费者性能配置
caijiajia.kafka.clusters.c1.maxPollRecords=5  # 每次从本地内存拉取的消息条数
caijiajia.kafka.clusters.c1.fetchMinByteSize=10240  # 消费者从 Kafka 拉取数据的最小字节数
caijiajia.kafka.clusters.c1.fetchMaxWaitMs=500  # Kafka 响应拉取请求的最大等待时间（可用于控制攒批）
caijiajia.kafka.clusters.c1.fetchMaxByteSize=10485760  # 消费一个 topic 所有分区的总大小（默认 10MB）
caijiajia.kafka.clusters.c1.maxPartitionFetchSize=1048576  # 消费单个分区的大小（默认 1MB）

# 超时配置
caijiajia.kafka.clusters.c1.sessionTimeoutMs=60000  # 会话超时时间
caijiajia.kafka.clusters.c1.requestTimeoutMs=30000  # 请求超时时间
caijiajia.kafka.clusters.c1.maxPollIntervalMs=300000  # 拉取数据超时时间（默认 5 分钟）
```

**并发消费注意事项**：
- 建议所有 Pod 的总并发消费数 ≤ Topic 的总分区数
- 通过 `concurrencies.${topic}` 配置每个 Pod 的并发数

### 死信 Topic 配置

```properties
# 配置死信 Topic 映射
caijiajia.kafka.clusters.c1.deadTopics.${topic}=${deadTopicName}
```

若配置了死信 Topic，消费失败（重试 3 次后仍失败）的消息会被投递到死信 Topic，后期可通过 REST API 进行补发。

### 完整配置示例

```properties
caijiajia.kafka.enabled=true

# 集群配置
caijiajia.kafka.clusters.c1.clusterName=logKafka
caijiajia.kafka.clusters.c1.bootstrapServers=kafka-broker1:9092
caijiajia.kafka.clusters.c1.authEnabled=false

# Producer 配置
caijiajia.kafka.clusters.c1.acks=1
caijiajia.kafka.clusters.c1.batchSize=32768
caijiajia.kafka.clusters.c1.compressType=gzip
caijiajia.kafka.clusters.c1.lingerMs=300

# Consumer 配置
caijiajia.kafka.clusters.c1.groupIds.topic-demo=GID-demo
caijiajia.kafka.clusters.c1.concurrencies.topic-demo=5
caijiajia.kafka.clusters.c1.maxPollRecords=5
caijiajia.kafka.clusters.c1.offsetReset=latest

# 死信 Topic
caijiajia.kafka.clusters.c1.deadTopics.topic-demo=topic-demo-dead
```

## 核心功能

### 消息生产

通过 `MQProducer` 接口发送消息：
- `send(String clusterName, Msg message, long timeoutMillis)`: 同步发送，返回 SendResponse
- `sendAsync(String clusterName, Msg message, AsyncCallbackSuccessfully succ, AsyncCallbackFailed failed)`: 异步发送，支持成功和失败回调
- `sendAsyncWithoutCallback(String clusterName, Msg message)`: 无回调异步发送（不保证成功）
- `getPartitions(String clusterName, String topic)`: 获取主题分区信息
- `partitionsFor(String clusterName, String topic)`: 获取 Topic 对应的分区编号

**重要提示**：
- `Msg` 中的 `key` 属性已废弃，无需初始化（使用黏性分区策略，提升发送吞吐量）
- 消息体大小限制：**不能超过 1MB (1048576 字节)**，否则抛出 `MessageBodyLengthExceededException`

消息模型 `Msg` 字段说明：
- `topic`: 消息主题（必填）
- `partition`: 分区号（可选，默认使用黏性分区策略）
- `headers`: 自定义消息头
- `value`: 消息体（字节数组，**不能超过 1MB**）
- `key`: **已废弃**，发送时默认为 null
- `timestamp`: 消息时间戳，默认当前时间

### 消息消费

通过 `MQConsumerFactory` 工厂创建消费者实例，每个进程（Pod）默认产生 5 个并发消费实例，可通过 `caijiajia.kafka.clusters.c1.concurrencies.${topic}=5` 进行调整。

**消费者创建方式**：
1. **单条处理**：`buildMQAutoConsumer(String clusterName, String topic, String groupId, MsgListener listener)`
2. **批量处理**：`buildMQAutoBatchConsumer(String clusterName, String topic, String groupId, MsgBatchListener listener)`

**监听器接口**：

```java
// 单条消息监听器
@FunctionalInterface
public interface MsgListener {
    boolean onMsg(Msg msg);  // 返回 true 表示处理成功，false 表示失败
}

// 批量消息监听器
@FunctionalInterface
public interface MsgBatchListener {
    /**
     * 批量消费消息
     * 1、若配置死信 topic，消费失败的消息将会投递到死信 topic 中
     * 2、若期望实现较好的攒批效果，请合理配置以下参数：
     *    - maxPollRecords: 每次调用 poll() 返回的最大记录数
     *    - fetchMinByteSize: 拉取数据的最小字节数
     *    - fetchMaxWaitMs: 最大等待时间
     * @param msgs 消息集合
     * @return 返回消费失败的消息 key 集合
     */
    Set<String> onMsg(List<Msg> msgs);
}
```

### 消费控制 API

项目提供 REST API 进行消费控制（`KafkaConsumerController` - `/cmp_rp/kafka`）：

- `GET /cmp_rp/kafka/pause?clusterName={}&topic={}&groupId={}`: 暂停消费
- `GET /cmp_rp/kafka/resume?clusterName={}&topic={}&groupId={}`: 恢复消费
- `GET /cmp_rp/kafka/metric/consume?topic={}`: 获取消费指标
- `GET /cmp_rp/kafka/metric/clear`: 清空消费指标
- `GET /cmp_rp/kafka/deadTopic/consume?clusterName={}&topic={}&groupId={}`: 死信 Topic 消费
- `GET /cmp_rp/kafka/preCheck?clusterName={}&topic={}&groupId={}`: 执行预检查
- `GET /cmp_rp/kafka/deadTopic/preCheck?clusterName={}&topic={}&deadTopic={}`: 死信 Topic 预检查

### 日志采样打印

kafka-starter 支持灵活的日志采样配置：

**日志类型**：
- `[MsgOut]`：生产者日志（默认**不打印**消息体）
- `[MsgIn]`：消费者日志（默认**打印**消息体，支持忽略消息体打印）

**日志字段**：
- `type`: kafka
- `reqId`: 请求 ID
- `producerApp`: 生产者应用名
- `topic`: Topic 主题
- `messageId`: 消息 ID
- `messageSize`: 消息大小
- `messageBody`: 消息体（仅消费端打印）
- `partition`: 分区（仅消费端打印）
- `consumerApp`: 消费者应用名（仅消费端打印）
- `consumerGroup`: 消费组名（仅消费端打印）
- `timestamp`: 消息时间戳
- `retry`: 消费重试次数，默认 0
- `version`: kafka-starter 版本号

**采样率配置**（区间 [0, 1]）：

| 采样率 | 效果 |
|-------|------|
| sampleRate = 0 | 不打印 |
| sampleRate = 1 | 全部打印 |
| sampleRate = 0.5 | 打印 50% |
| sampleRate = 0.01 | 打印百分之一 |
| sampleRate = 0.001 | 打印千分之一 |
| sampleRate = 0.0001 | 打印万分之一 |
| sampleRate < 0 | 不打印 |
| sampleRate > 1 | 全部打印 |

**日志配置示例**（假设有三个 Topic：topic-1、topic-2、topic-3）：

```properties
# 全部 Topic 都不打印
caijiajia.kafka.log.topics.all.sampleRate=0

# 全部 Topic 都打印 10%
caijiajia.kafka.log.topics.all.sampleRate=0.1

# topic-1 不打印日志（优先级高于默认）
caijiajia.kafka.log.topics.topic-1.sampleRate=0

# topic-2 打印万分之一日志（优先级高于默认）
caijiajia.kafka.log.topics.topic-2.sampleRate=0.0001

# topic-3 打印全部日志，但不打印消息体
caijiajia.kafka.log.topics.topic-3.sampleRate=1
caijiajia.kafka.log.topics.topic-3.excludes=MESSAGE_BODY
```

### 消息失败处理机制

**发送失败**：
- 当发送失败时，将最多重试 3 次（`maxRetries=3`），超过则丢弃
- 可通过配置 `caijiajia.kafka.clusters.c1.maxRetries=3` 调整重试次数

**消费失败**：
1. 当消费失败时（`MsgListener` 返回 `false`），将重新投递到当前 Topic，最多重试 3 次
2. 超过 3 次消费仍失败：
   - **若配置了死信 Topic**：失败消息投递到死信 Topic，后期可通过 REST API 补发
   - **若未配置死信 Topic**：数据丢弃
3. 重新发送时也可能发送失败（最多重试 3 次），超过 3 次则数据丢弃

**注意**：重新发送时若发送失败，可能导致重新消费次数减少。

### 消息系统头

`Msg.SysKeys` 定义的系统消息头：
- `M__REQID`: 消息请求 ID
- `M__MSGID`: 源消息 ID
- `M__SOURCEAPP`: 源应用名称
- `M__SOURCE_BORNHOSTADDR`: 源 POD 名称
- `M__RECONSUMETIMES`: 消费次数
- `M__BORNTIMESTAMP`: 生产时间戳
- `M__SEND_WITH_RETRY`: 重试发送标记
- `retry`: 重试次数
- `M__CLUSTER_NAME`: 集群名称
- `offset`: 消费偏移量

## 架构设计要点

### 连接管理
`KafkaConnectionManager` 负责管理多集群的 Producer 和 Consumer 实例创建，位于 `kafka-starter/src/main/java/cn/caijiajia/kafka/core/kafka/KafkaConnectionManager.java`：
- 支持 SASL 认证配置（SCRAM-SHA-256）
- 管理多集群连接池
- 集成指标采集（`ClientMetricsExporter`）
- 支持 Producer/Consumer 实例创建和管理

### 消息处理流程
1. 消息通过 `KafkaMessageConverter` 进行格式转换
2. `KafkaMessageHandler` 处理消息消费逻辑
3. 失败消息通过 `KafkaFallbackPolicy` 进行回退处理（重新投递或死信队列）
4. `TopicAndGroupCollector` 收集 Topic 和消费组信息

### 监控与日志
- `KafkaLogger`: 统一日志记录，支持采样率配置
- `ClientMetricsExporter`: 指标导出到 Prometheus
- `ClientSummaryMetrics`: 消费指标聚合

### 自动配置
`KafkaMQComponentConfiguration` 负责 Spring Boot 自动配置，注册以下核心 Bean：
- `MQProducer`: Kafka 消息生产者
- `MQConsumerFactory`: Kafka 消费者工厂
- `KafkaConnectionManager`: 连接管理器
- `KafkaLogger`: 日志记录器
- `ClientMetricsExporter`: 指标导出器

## 使用示例

### 1. 同步发送消息

```java
@Autowired
private MQProducer producer;

public void sendMsg(String msgInfo) {
    String topic = "topic-demo";
    String clusterName = "logKafka";  // 与配置中的 clusterName 保持一致

    byte[] body = msgInfo.getBytes(Charsets.UTF_8);
    Msg msg = Msg.builder()
        .topic(topic)
        .value(body)
        .build();

    // 同步发送，超时时间 10 秒
    SendResponse response = producer.send(clusterName, msg, 10000);
    log.info("发送成功，offset: {}", response.getOffset());
}
```

### 2. 异步发送消息

```java
@Autowired
private MQProducer producer;

public void sendAsync(String msgInfo) {
    String topic = "topic-demo";
    String clusterName = "logKafka";

    byte[] body = msgInfo.getBytes(Charsets.UTF_8);
    Msg msg = Msg.builder()
        .topic(topic)
        .value(body)
        .build();

    producer.sendAsync(clusterName, msg,
        resp -> {
            // 处理消息发送成功
            log.info("发送成功: {}", JSON.toJSONString(resp));
        },
        ex -> {
            // 处理消息发送失败
            log.error("发送失败", ex);
        }
    );
}
```

### 3. 单条消息消费

实现 `SmartInitializingSingleton` 接口，在所有单例 Bean 初始化后创建消费者：

```java
@Component
public class MyKafkaConsumer implements SmartInitializingSingleton {

    @Autowired
    private MQConsumerFactory factory;

    @Override
    public void afterSingletonsInstantiated() {
        String clusterName = "logKafka";  // 需与 kafka 配置的 clusterName 一致
        String topic = "topic-demo";
        String groupId = "GID-demo";

        try {
            factory.buildMQAutoConsumer(clusterName, topic, groupId, msg -> {
                // 处理业务消息
                log.info("收到消息: {}", JSON.toJSONString(msg, SerializerFeature.PrettyFormat));
                String content = msg.getMsgBodyAsString();

                // 业务逻辑处理
                // ...

                // 返回消费结果
                // true: 消费成功
                // false: 消费失败，会重试 3 次
                return true;
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
```

### 4. 批量消息消费

适用于异步线程池处理、合并写 SQL 等场景：

```java
@Component
@Slf4j
public class KafkaBatchConsumer implements SmartInitializingSingleton {

    @Autowired
    private MQConsumerFactory factory;

    @Override
    public void afterSingletonsInstantiated() {
        String clusterName = "logKafka";  // 需与 kafka 配置的 clusterName 一致
        String topic = "topic-demo";
        String groupId = "GID-demo-batch";

        try {
            factory.buildMQAutoBatchConsumer(clusterName, topic, groupId, msgList -> {
                log.info("批量消费消息，数量: {}", msgList.size());

                // 业务逻辑处理
                Set<String> failedKeys = Sets.newHashSet();
                for (Msg msg : msgList) {
                    try {
                        // 处理消息
                        String content = msg.getMsgBodyAsString();
                        // ... 业务逻辑
                    } catch (Exception e) {
                        // 处理异常，将失败消息的 key 放入 Set 集合
                        // 若配置了死信 topic，失败消息会被发送到死信 topic
                        failedKeys.add(msg.getHeader(Msg.SysKeys.MSG_ID_HEADER));
                        log.error("消息处理失败", e);
                    }
                }

                // 返回失败消息的 key 集合
                return failedKeys;
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
```

## 常见问题

### client.id 冲突警告

虽然用户配置了 `client.id`，但代码中可能对 `clientId` 设置了前缀和后缀，导致自动拼接。

**场景区分**：
1. **TOB 场景**（如平安）：根据 `clientId` 进行身份认证，此场景可能导致启动时出现 WARN 异常（无法避免）
2. **一般场景**：不同客户端 `client.id` 可以随机生成（可以避免）

典型警告日志：
```
WARN - Error registering AppInfo mbean
javax.management.InstanceAlreadyExistsException: kafka.consumer:type=app-info,id=consumer-xxx
```

**解决方案**：
- 一般场景：可忽略该 WARN，不影响功能
- TOB 场景：需要配置 `producerClientId` 和 `consumerClientId`

### 消息体超限异常

消息体大小不能超过 **1MB (1048576 字节)**，否则抛出 `MessageBodyLengthExceededException`：

```
ERROR - Kafka message body length expected 1048576byte=1M, but actually length is 37191810B.
cn.caijiajia.kafka.api.MessageBodyLengthExceededException: Kafka message body length expected 1048576byte=1M, but actually length is 37191810B.
```

**解决方案**：
1. 拆分大消息为多条小消息
2. 压缩消息内容
3. 使用对象存储（如 OSS），只发送对象 URL

### 资源申请流程

使用前需向运维申请以下资源：
1. **Kafka 集群地址**（指定环境）
2. **Topic 名称及分区数**
3. **消费组名称**
4. **告警负责人**

**注意**：
- 运维默认提供共享 Kafka 集群
- 如需资源隔离，请与运维协商独立集群

