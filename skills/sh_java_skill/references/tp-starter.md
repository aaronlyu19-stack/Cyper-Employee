# Tp Starter

## 快速开始

### 1. 添加依赖

在项目的 `pom.xml` 中添加以下依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>tp-starter</artifactId>
</dependency>
```

### 2. 创建线程池

#### 方式一：Bean 注解声明

支持 `ThreadPoolExecutor` 和 Spring 的 `ThreadPoolTaskExecutor`：

```java
@Configuration
public class ThreadPoolConfiguration {

    @Bean
    @Dtp(name = "业务线程池")
    public ThreadPoolExecutor myPool() {
        return new ThreadPoolExecutor(
            4,                                      // 核心线程数
            10,                                     // 最大线程数
            1, TimeUnit.MINUTES,                   // 线程空闲时间
            new LinkedBlockingQueue<>(800),        // 工作队列
            new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
        );
    }

    @Bean
    @Dtp(name = "任务执行线程池")
    public ThreadPoolTaskExecutor myTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(800);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }
}
```

#### 方式二：编程方式创建

使用 `DtpExecutor` 静态方法或构造函数创建：

```java
DtpExecutor executor = DtpExecutor.newInstance("订单处理线程池", 4, 10, 800);
```

## 监控指标

组件提供以下 Prometheus 格式的监控指标，所有指标均包含线程池名称标签以及系统标签（如 pod 名称、应用名称等）：

| 序号 | 指标名称 | 类型 | 说明 |
|------|---------|------|------|
| 1 | tp_core_size_total | Gauge | 核心线程数 |
| 2 | tp_max_size_total | Gauge | 最大线程数 |
| 3 | tp_current_size_total | Gauge | 当前线程数 |
| 4 | tp_active_size_total | Gauge | 活跃线程数 |
| 5 | tp_queue_max_size_total | Gauge | 队列最大长度 |
| 6 | tp_queue_current_size_total | Gauge | 队列当前长度 |
| 7 | tp_task_fail_total | Counter | 任务执行失败数 |
| 8 | tp_task_reject_total | Counter | 任务拒绝数 |
| 9 | tp_task_wait_millis_total | Summary | 任务等待时间（毫秒） |
| 10 | tp_task_execute_millis_total | Summary | 任务执行时间（毫秒） |
| 11 | tp_task_request_total | Counter | 任务提交数（execute/submit 调用次数） |
| 12 | tp_task_complete_total | Counter | 任务完成数（包括异常任务） |

## 监控面板

可以通过 Grafana 查看线程池监控数据：
```
http://grafana.dmz03.ali-bj-prd01.shuheo.net/d/3nuzfxkIz/gcxl-05-spring-boot-app-for-developer-ack?orgId=6
```

## 告警配置

目前组件不提供通用告警规则，建议根据实际业务场景和指标配置个性化告警。

常见告警场景参考：
- 队列堆积：`tp_queue_current_size_total / tp_queue_max_size_total > 0.8`
- 任务拒绝：`increase(tp_task_reject_total[5m]) > 0`
- 线程池饱和：`tp_active_size_total >= tp_max_size_total`
- 任务等待时间过长：`tp_task_wait_millis_total{quantile="0.99"} > 5000`

## 核心组件

### 核心类说明

- **DtpExecutor**：增强的线程池执行器，继承自 `ThreadPoolExecutor`，提供监控能力
- **@Dtp**：线程池标注注解，用于标记需要监控的线程池 Bean
- **DtpRegistry**：线程池注册中心，管理所有监控线程池实例
- **TpMetricCollector**：指标收集器，负责收集和暴露 Prometheus 指标
- **MetricsEnhance**：指标增强器，为线程池添加监控能力
- **RunnableWrapper**：任务包装器，支持 MDC 传递和指标统计

### 项目结构

```
src/main/java/cn/caijiajia/tp/starter/
├── core/                          # 核心功能
│   ├── Dtp.java                  # 线程池注解
│   ├── DtpExecutor.java          # 增强线程池
│   ├── DtpRegistry.java          # 线程池注册中心
│   ├── DtpThreadFactory.java     # 线程工厂
│   ├── TpBeanProcessor.java      # Bean 后置处理器
│   └── ...
├── metric/                        # 指标收集
│   ├── TpMetricCollector.java    # Prometheus 指标收集器
│   ├── MetricsEnhance.java       # 指标增强
│   └── SummaryRegistry.java      # Summary 指标注册
├── wrapper/                       # 任务包装器
│   ├── MetricWrapper.java        # 指标统计包装
│   ├── MdcWrapper.java           # MDC 传递包装
│   └── ...
└── DtpAutoConfiguration.java     # 自动配置类
```

## 技术栈

- Java 8+
- Spring Boot
- Micrometer & Prometheus
- Maven
