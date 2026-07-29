## 项目简介

这是一个基于 Spring Boot 和 RabbitMQ 的多集群管理 Starter 组件，用于动态配置和管理多个 RabbitMQ 集群的连接工厂、模板和管理器。支持多集群配置、动态注册 Bean、以及环境变量驱动的初始化。

## 核心架构

### 1. 多集群管理机制

项目通过 `CjjClusterManager` 实现 `BeanDefinitionRegistryPostProcessor` 接口，在 Spring 容器初始化阶段动态注册 RabbitMQ 相关的 Bean：

- **配置读取阶段** (`setEnvironment`): 通过 `RabbitMQConfigReader` 从环境变量中提取所有 `caijiajia.amqp*` 前缀的集群配置
- **Bean 注册阶段** (`postProcessBeanDefinitionRegistry`): 为每个集群动态注册 `ConnectionFactory`、`RabbitTemplate` 和 `RabbitAdmin`
- **Bean 定义修改阶段** (`postProcessBeanFactory`): 对声明式资源进行二次处理，包括设置默认 admin、校验 admin 是否存在、处理禁用逻辑
- **初始化阶段** (`afterSingletonsInstantiated`): 初始化所有 `RabbitAdmin` 实例

关键实现位于: `src/main/java/cn/caijiajia/rabbitmq/clusters/CjjClusterManager.java`

### 2. 集群配置格式

每个集群通过环境变量配置，命名规则为 `caijiajia.{clusterName}.{property}`：

```properties
caijiajia.amqp01.addresses=host1:5672,host2:5672
caijiajia.amqp01.instanceId=实例ID(AK模式必须)
caijiajia.amqp01.username=用户名或AccessKey
caijiajia.amqp01.password=密码或SecretKey
caijiajia.amqp01.virtualHost=虚拟主机
caijiajia.amqp01.akMode=true|false (默认true)
caijiajia.amqp01.enabled=true|false (默认true)
caijiajia.amqp01.channelMax=通道最大数(默认4096)
```

### 3. Bean 命名规则

每个集群会生成以下 Bean (以 `amqp01` 为例):

- `amqp01ConnectionFactory` - 消费者连接工厂 (注册到 IOC 容器)
- `amqp01ProducerConnectionFactory` - 生产者连接工厂 (不注册到 IOC 容器)
- `amqp01Template` - RabbitTemplate (用于发送消息)
- `amqp01Admin` - RabbitAdmin (用于声明资源)

**特殊规则**：
- `amqp01` 集群的 Bean 会被标记为 `@Primary`
- `amqp01Template` 还会注册别名 `rabbitTemplate` (向下兼容)
- `amqp01Admin` 还会注册别名 `amqpRabbitAdmin` (向下兼容)
- `asyncRabbitTemplate` 会额外为 `amqp01` 集群创建

### 4. 凭证管理

支持两种凭证模式 (在 `AmqpConfigHolder` 中处理):

- **AK 模式** (`akMode=true`): 使用 `AliyunCredentialsProvider`，基于 AccessKey/SecretKey 和 instanceId 动态生成凭证
- **静态模式** (`akMode=false`): 使用 `DefaultCredentialsProvider`，直接使用用户名和密码

### 5. 资源声明机制

所有继承 `AbstractDeclarable` 的 Bean (Exchange、Queue、Binding) 需要指定 `declared-by` 属性，用于确定由哪个 `RabbitAdmin` 声明资源：

- 如果不指定 `declared-by`，默认使用 `amqp01Admin`
- 支持多个 admin 声明同一个资源（多集群场景）
- 系统会自动校验 admin 是否存在，不存在则剔除或注销 Bean 定义

### 6. 禁用机制

支持两级禁用：

- **全局禁用**: `caijiajia.rabbitmq.enabled=false` 禁用所有 RabbitMQ 功能
- **集群禁用**: `caijiajia.amqp{N}.enabled=false` 禁用特定集群

禁用后相关的 Bean 定义会被自动注销，不影响应用启动。

### 7. 线程池配置

生产者支持同步和异步两种模式：
- 同步模式 (`sync=true`): 消息发送在调用线程执行
- 异步模式 (`sync=false`): 使用独立线程池发送消息 (由 `AMQPThreadPoolProperties` 配置)

### 8. 日志追踪

集成 Brave 链路追踪，通过 `SpringRabbitTracing` 实现：
- 生产者: `TracingMessagePostProcessor` 注入追踪信息
- 消费者: `TracingRabbitListenerAdvice` 提取追踪信息
- 日志打印: `AMQPLogPrinter` 按 exchange 维度控制日志输出

### 9. 跨主体MQ通信配置

为满足多主体 AMQP 通信需求，在数禾主体下，单独部署一套跨主体通信专用 AMQP 实例，并用 vhost 区分隔离通信：

| 集群名 | vhost | 说明 | 关联公共配置组 |
|--------|-------|------|----------------|
| amqp01 | prod01 | 各主体下默认 vhost，不支持跨主体通信 | mqplus.amqp |
| amqp02 | sh_zhx | 数禾与中禾信的 MQ 通信 | mqplus.amqp_cross_zhx |
| amqp03 | sh_xd | 数禾与重庆小贷的 MQ 通信 | mqplus.amqp_cross_xd |

**配置说明**：
- `amqp01` 为默认集群，用于主体内部通信
- `amqp02` 和 `amqp03` 为跨主体通信集群，通过不同的 virtualHost 实现隔离
- 跨主体通信时，需要在配置中心配置对应的公共配置组（如 `mqplus.amqp_cross_zhx`）
- 每个主体应用根据实际需要配置相应的集群连接信息

**跨主体通信示例**：

```properties
# 数禾主体配置 - 与中禾信通信
caijiajia.amqp02.addresses=xxx.mq-amqp.cn-beijing-a.aliyuncs.com
caijiajia.amqp02.instanceId=xxxxx
caijiajia.amqp02.username=xxx
caijiajia.amqp02.password=xxx
caijiajia.amqp02.virtualHost=sh_zhx
```

```java
// 发送消息到中禾信
@Autowired
@Qualifier("amqp02Template")
private RabbitTemplate zhxTemplate;

public void sendToZhx(String message) {
    zhxTemplate.convertAndSend("cross.exchange", "zhx.key", message);
}
```

## 使用示例

### 1. 配置多集群环境变量

```properties
# 集群1 - 阿里云 RabbitMQ (AK模式) - 数禾环境默认配置
caijiajia.amqp01.addresses=1017769406130645.mq-amqp.cn-beijing-a.aliyuncs.com
caijiajia.amqp01.instanceId=1017769406130645
caijiajia.amqp01.username=xxx
caijiajia.amqp01.password=xxx
caijiajia.amqp01.virtualHost=prod01

# 集群2 - 跨主体通信 (中禾信)
caijiajia.amqp02.addresses=xxx.mq-amqp.cn-beijing-a.aliyuncs.com
caijiajia.amqp02.instanceId=xxxxx
caijiajia.amqp02.username=xxx
caijiajia.amqp02.password=xxx
caijiajia.amqp02.virtualHost=sh_zhx
```

### 2. 资源声明 (applicationContext.xml)

#### 示例 1: 数禾环境默认配置

数禾环境默认使用 `caijiajia.amqp01.*` 配置，资源声明时无需指定 `declared-by`（默认使用 `amqp01Admin`）：

```xml
<!-- 声明队列 (默认在 amqp01 集群) -->
<cjjrabbit:queue name="mqplus.queue.sh" />

<!-- 声明交换机和绑定 -->
<rabbit:fanout-exchange name="mqplus.exchange.sh">
    <rabbit:bindings>
        <rabbit:binding queue="mqplus.queue.sh"/>
    </rabbit:bindings>
</rabbit:fanout-exchange>

<!-- 消费者监听容器 -->
<cjjrabbit:listener-container connection-factory="connectionFactory"
                              concurrency="5"
                              max-concurrency="50"
                              prefetch="5"
                              message-converter="jsonConverter"
                              advice-chain="retryAdvice">
    <cjjrabbit:listener ref="testConsumer" queues="mqplus.queue.sh" />
</cjjrabbit:listener-container>
```

#### 示例 2: 中禾信跨主体通信配置

在数禾 VPC 下，同时需要连接主 AMQP 实例（`amqp01`）和跨主体专用 AMQP 实例（`amqp02`）时，需要增加 `caijiajia.amqp02.*` 配置，并在资源声明时指定 `declared-by="amqp02Admin"`：

```xml
<!-- 声明队列 (在 amqp02 集群) -->
<cjjrabbit:queue name="mqplus.queue.zhx" declared-by="amqp02Admin"/>

<!-- 声明交换机和绑定 -->
<rabbit:fanout-exchange name="mqplus.exchange.zhx" declared-by="amqp02Admin">
    <rabbit:bindings>
        <rabbit:binding queue="mqplus.queue.zhx" />
    </rabbit:bindings>
</rabbit:fanout-exchange>

<!-- 消费者监听容器 (使用 amqp02ConnectionFactory) -->
<cjjrabbit:listener-container connection-factory="amqp02ConnectionFactory"
                              concurrency="5"
                              max-concurrency="50"
                              prefetch="5"
                              message-converter="jsonConverter"
                              advice-chain="retryAdvice">
    <cjjrabbit:listener ref="testConsumer" queues="mqplus.queue.zhx"/>
</cjjrabbit:listener-container>
```

#### declared-by 使用说明

Exchange、Queue 需要按集群隔离声明，通过 `declared-by` 属性实现：

| declared-by 示例 | 效果 |
|-----------------|------|
| `<cjjrabbit:queue name="mqplus.queue.sh"/>` <br> `<rabbit:fanout-exchange name="mqplus.exchange.sh">` | 未指定，默认在 amqp01 集群声明<br>（兼容数禾存量应用的配置） |
| `<cjjrabbit:queue name="mqplus.queue.zhx" declared-by="amqp02Admin"/>` <br> `<rabbit:fanout-exchange name="mqplus.exchange.zhx" declared-by="amqp02Admin">` | 仅在 amqp02 集群声明 |
| `<cjjrabbit:queue name="mqplus.queue.common" declared-by="amqp02Admin,amqp03Admin"/>` | 同时在 amqp02、amqp03 集群声明 |

**特殊说明**：少量公共资源（如死信队列）会在每个集群都自动注册（组件内置白名单）：
- `alert.exchange.dead`
- `rabbitmqagent.queue.dead`

### 3. 发送消息

```java
@Service
public class OrderService {

    @Autowired
    private RabbitTemplate rabbitTemplate; // 默认集群 (amqp01)

    @Autowired(required = false)
    @Qualifier("amqp02Template")
    private RabbitTemplate amqp02Template; // 中禾信集群

    public void createOrder(Order order) {
        // 示例1：发送到默认集群 (amqp01)
        rabbitTemplate.convertAndSend("order.exchange.sh", "order.create", order);

        // 示例2：延时发送到默认集群
        // 延时单位：毫秒，最大不超过 24 小时，仅阿里云 AMQP 实例支持
        long delay = 5000; // 延时 5 秒
        rabbitTemplate.convertAndSend("order.exchange.sh", "order.create", order, delay);

        // 示例3：发送到中禾信集群 (amqp02)
        amqp02Template.convertAndSend("order.exchange.zhx", "order.payment", order);
    }
}
```

### 4. 消费消息

```java
@Slf4j
@Component("testConsumer")
public class TestConsumer implements MessageListener {

    @Override
    public void onMessage(Message message) {
        log.info("消费消息队列:{}", message.toString());
    }
}
```

**说明**：
- 消费者通过 `applicationContext.xml` 中的 `<cjjrabbit:listener-container>` 配置
- 使用 `connection-factory` 属性指定连接工厂（`connectionFactory` 对应 amqp01，`amqp02ConnectionFactory` 对应 amqp02）
- 消费者实现 `MessageListener` 接口，通过 `ref` 属性引用

### 5. 日志打印控制

https://wiki.caijj.net/pages/viewpage.action?pageId=167289489



