# Metrics-Starter

## 介绍

本库有两个目标：

1. 降低建立符合Prometheus指标采集要求的数据Exporter的开发成本。
2. 统一控制指标的生成，规范指标定义风格与命名要求，进行必要的量级检查，避免劣质的指标设定把Prometheus服务搞挂。

## 使用方法

### 依赖

1. 添加maven依赖
    ```xml
    <dependency>
        <groupId>cn.caijiajia</groupId>
        <artifactId>metrics-starter</artifactId>
        <version>${project.release.version}</version>
    </dependency>
    ```

1. 确认ComponentScan包括了`cn.caijiajia.metrics`，以Spring Boot应用为例。
    ```java
       @ComponentScan("cn.caijiajia")
    ```

### 指标类型

1. 系统指标
      * 指标前缀：无
      * 暴露地址：`/actuator/prometheus`
      * 使用场景：系统性指标，例如：tomcat链接池，quartz监控等

         ```java
            @Autowired
            private ServiceMetrics serviceMetrics;
         ```

2. 业务指标
      * 指标前缀：`business_`
      * 暴露地址：`/actuator/exportedmetrics`
      * 使用场景：业务指标，例如：放款数、融资成功数等

         ```java
            @Autowired
            private BusinessMetrics businessMetrics;
         ```

### 暴露指标

1. 指标名默认会增加前缀
      ```java
         Map<String, String> tags = new LinkedHashMap();
         // 插入你需要的Tag
         businessMetrics.count(GATEWAY_API, tags, 1.0);
         businessMetrics.gauge(GATEWAY_API, tags, 1.0);
      ```

2. 指标名不增加前缀
      ```java
         Map<String, String> tags = new LinkedHashMap();
         // 插入你需要的Tag
         businessMetrics.countWithoutPrefix(GATEWAY_API, tags, 1.0);
         businessMetrics.gaugeWithoutPrefix(GATEWAY_API, tags, 1.0);
      ```

### 删除指标
1. 根据名称删除
      ```java
         businessMetrics.remove(GATEWAY_API);
      ```

2. 根据名称和tag key删除
      ```java
         businessMetrics.remove(GATEWAY_API, new HashSet<String>(), Meter.Type.COUNTER);
      ```

3. 根据名称和tag key和value删除
      ```java
         businessMetrics.remove(GATEWAY_API, new LinkedHashMap<String, String>(), Meter.Type.COUNTER);
      ```

### 如何在每次prometheus采集指标时计算一次指标？
1. 以BusinessMetrics为例，实现`MetricsEndpointInterceptor`
      ```java
         @Component
         public class BusinessMetricsEndpointInterceptor implements MetricsEndpointInterceptor {

             @Autowired
             private BusinessMetrics businessMetrics;

             @Override
             public AbstractMetricsExporter exporter() {
                 return businessMetrics;
             }

             @Override
             public void preHandle() {
                 // 在这里计算指标
                 businessMetrics.count("test1", new LinkedHashMap(), 1);
                 businessMetrics.gauge("test2", new LinkedHashMap(), 1);
             }

             @Override
             public void postHandle() {
                 // nothing need do
             }
         }
      ```

### 如何实现自己的指标收集器和暴露点
1. 实现`AbstractMetricsExporter`
      ```java
         @Component
         public class CustomizedMetrics extends AbstractMetricsExporter {

             public CustomizedMetrics() {
                 // 指标前缀
                 super(StringUtils.EMPTY);
             }
         }
      ```
2. 实现`Controller`
      ```java
         @Autowired
         private CustomizedMetrics customizedMetrics;

         @GetMapping(value = "/metric", produces = {Constant.CONTENT_TYPE_004})
         public String reportMetric() {
            // 暴露指标
            customizedMetrics.count("test1", new LinkedHashMap(), 1);
            customizedMetrics.gauge("test2", new LinkedHashMap(), 1);
            return customizedMetrics.scrape():
         }
      ```

### 注意点
1. 避免 beanPostProcessor 直接或间接依赖 PrometheusMeterRegistry (或者 ServiceMetric 或者 BusinessMetrics)
   原因是过早初始化 PrometheusMeterRegistry, 会导致 micrometer 包里的 MeterRegistryPostProcessor 无法注册 PrometheusMeterRegistry, 从而 /actuator/prometheus endpoint 缺失 jvm/tomcat 等指标.
