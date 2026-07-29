# logmonitor-starter

## 介绍

本库用于日志监控的集成与使用, 使用该 sdk 打印的日志才可以用于指标生成(普通 normal 类型的日志无法用于指标生成)。

## 如何使用
### 1.引入maven依赖
```
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>logmonitor-starter</artifactId>
</dependency>
```
如果使用kafka发送, 不需要打印日志, 还需要引入kafka-starter依赖
```
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>kafka-starter</artifactId>
</dependency>
```
### 2.打印日志

#### 2.1 基础打印
```
MetricsLogger.logJson(bizKey, bizObject)  // 原样打印
MetricsLogger.logJson(bizKey, bizObject, true)  // 脱敏打印
```


#### 2.2 只发kafka, 不打印日志
```
@Autowired
private MetricsKafkaLogger metricsKafkaLogger;

metricsKafkaLogger.logJson("test_hx_2", bizObject);
```

#### 日志输出样例

>`2020-09-29 09:58:37.515 [http-nio-8080-exec-1] [c.c.logmonitor.logger.MetricsLogger] [INFO ] [0] - [LogMonitor-new]: ee_application_build:{"content":{"context":"devops","time":3000,"status":"success"},"cluster":"ali-bj-dev01"} [ e258b3dff778bf94 ]`

### 3.配置规则
bizObject 示例:
```java
Map<String, Object> bizObject = new HashMap<>();
bizObject.put("context", "devops");
bizObject.put("time", 3000);
bizObject.put("status", "success");
```
或者是自定义对象:
```java
public class AppBuildLog {
    private String context;
    private Integer time;
    private String status;
    // getter setter
}
```
这些字段可参与指标生成, 具体规则如下:
[wiki地址](http://wiki.caijj.net/pages/viewpage.action?pageId=112709834)

### 4.系统配置参数
caijiajia.logmonitor.timeout=3000
caijiajia.kafka.clusters.c1.clusterName=logKafka
caijiajia.kafka.clusters.c1.bootstrapServers=
* dev alikafka-pre-cn-j672yvd48003-1-vpc.alikafka.aliyuncs.com:9092,alikafka-pre-cn-j672yvd48003-2-vpc.alikafka.aliyuncs.com:9092,alikafka-pre-cn-j672yvd48003-3-vpc.alikafka.aliyuncs.com:9092
* sit alikafka-pre-cn-wwo3a8cr7001-1-vpc.alikafka.aliyuncs.com:9092,alikafka-pre-cn-wwo3a8cr7001-2-vpc.alikafka.aliyuncs.com:9092,alikafka-pre-cn-wwo3a8cr7001-3-vpc.alikafka.aliyuncs.com:9092
* pre 10.1.10.26:9092,10.1.10.27:9092,10.1.10.25:9092
* prod alikafka-pre-cn-bl03serr0003-1-vpc.alikafka.aliyuncs.com:9092,alikafka-pre-cn-bl03serr0003-2-vpc.alikafka.aliyuncs.com:9092,alikafka-pre-cn-bl03serr0003-3-vpc.alikafka.aliyuncs.com:9092


caijiajia.kafka.clusters.c1.authEnabled=false
caijiajia.kafka.log.topics.all.sampleRate=0

#### 4.1 可选参数
caijiajia.logmonitor.timeout=3000
caijiajia.logmonitor.topic=LogMonitorETL

更多参数调优可参考: https://wiki.caijj.net/pages/viewpage.action?pageId=112691557

如果在朴道环境, 可参考 banyan 的系统配置
